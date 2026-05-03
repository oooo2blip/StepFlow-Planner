package com.stepflow.planner.service;

import com.stepflow.planner.dto.StepCreateRequest;
import com.stepflow.planner.dto.StepUpdateRequest;
import com.stepflow.planner.entity.Goal;
import com.stepflow.planner.entity.Step;
import com.stepflow.planner.entity.StepDependency;
import com.stepflow.planner.enums.StepStatus;
import com.stepflow.planner.repository.GoalRepository;
import com.stepflow.planner.repository.StepDependencyRepository;
import com.stepflow.planner.repository.StepRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
public class StepService {
    
    private final StepRepository stepRepository;
    private final GoalRepository goalRepository;
    private final StepDependencyRepository dependencyRepository;
    
    public List<Step> getStepsByGoalId(Long goalId) {
        List<Step> steps = stepRepository.findByGoalIdOrderBySortOrderAsc(goalId);
        steps.forEach(this::enrichStep);
        return steps;
    }
    
    public Optional<Step> getStepById(Long id) {
        return stepRepository.findById(id).map(step -> {
            enrichStep(step);
            return step;
        });
    }
    
    private void enrichStep(Step step) {
        List<StepDependency> dependencies = dependencyRepository.findByStep(step);
        step.setPrerequisiteStepIds(
                dependencies.stream()
                        .map(dep -> dep.getPrerequisiteStep().getId())
                        .collect(Collectors.toList())
        );
        step.setCanExecute(canStepExecute(step));
    }
    
    private boolean canStepExecute(Step step) {
        if (step.getStatus() == StepStatus.COMPLETED) {
            return false;
        }
        if (step.getStatus() == StepStatus.IN_PROGRESS) {
            return true;
        }
        if (step.getStatus() == StepStatus.READY) {
            return true;
        }
        
        List<StepDependency> dependencies = dependencyRepository.findByStep(step);
        for (StepDependency dep : dependencies) {
            Step prerequisite = dep.getPrerequisiteStep();
            if (prerequisite.getStatus() != StepStatus.COMPLETED) {
                return false;
            }
        }
        
        return true;
    }
    
    @Transactional
    public Step createStep(StepCreateRequest request) {
        log.info("创建步骤: {}", request.getName());
        
        Goal goal = goalRepository.findById(request.getGoalId())
                .orElseThrow(() -> new RuntimeException("目标不存在: " + request.getGoalId()));
        
        Step step = new Step();
        step.setGoal(goal);
        step.setName(request.getName());
        step.setDescription(request.getDescription());
        
        if (request.getSortOrder() != null) {
            step.setSortOrder(request.getSortOrder());
        } else {
            int maxSortOrder = stepRepository.findByGoalIdOrderBySortOrderAsc(goal.getId())
                    .stream()
                    .mapToInt(Step::getSortOrder)
                    .max()
                    .orElse(-1);
            step.setSortOrder(maxSortOrder + 1);
        }
        
        step.setStatus(StepStatus.NOT_STARTED);
        Step savedStep = stepRepository.save(step);
        
        if (request.getPrerequisiteStepIds() != null && !request.getPrerequisiteStepIds().isEmpty()) {
            for (Long prerequisiteId : request.getPrerequisiteStepIds()) {
                if (!prerequisiteId.equals(savedStep.getId())) {
                    addDependency(savedStep.getId(), prerequisiteId);
                }
            }
        }
        
        updateStepStatusAndDependents(savedStep);
        
        return stepRepository.findById(savedStep.getId())
                .map(step1 -> {
                    enrichStep(step1);
                    return step1;
                })
                .orElse(savedStep);
    }
    
    @Transactional
    public Optional<Step> updateStep(Long id, StepUpdateRequest request) {
        log.info("更新步骤: {}", id);
        
        return stepRepository.findById(id).map(step -> {
            if (request.getName() != null) {
                step.setName(request.getName());
            }
            if (request.getDescription() != null) {
                step.setDescription(request.getDescription());
            }
            if (request.getSortOrder() != null) {
                step.setSortOrder(request.getSortOrder());
            }
            
            Step savedStep = stepRepository.save(step);
            
            if (request.getPrerequisiteStepIds() != null) {
                updateDependencies(savedStep, request.getPrerequisiteStepIds());
            }
            
            if (request.getStatus() != null) {
                updateStepStatus(savedStep, request.getStatus());
            }
            
            enrichStep(savedStep);
            return savedStep;
        });
    }
    
    @Transactional
    public void updateStepStatus(Step step, StepStatus newStatus) {
        log.info("更新步骤状态: {} -> {}", step.getId(), newStatus);
        
        if (newStatus == step.getStatus()) {
            return;
        }
        
        if (newStatus == StepStatus.READY || newStatus == StepStatus.IN_PROGRESS) {
            if (!canStepExecute(step)) {
                throw new RuntimeException("前置步骤未完成，无法执行此步骤");
            }
        }
        
        step.setStatus(newStatus);
        stepRepository.save(step);
        
        if (newStatus == StepStatus.COMPLETED) {
            unlockDependentSteps(step);
        }
    }
    
    private void unlockDependentSteps(Step completedStep) {
        log.info("检查依赖步骤: {}", completedStep.getId());
        
        List<StepDependency> dependents = dependencyRepository.findByPrerequisiteStep(completedStep);
        
        for (StepDependency dep : dependents) {
            Step dependentStep = dep.getStep();
            updateStepStatusAndDependents(dependentStep);
        }
    }
    
    private void updateStepStatusAndDependents(Step step) {
        if (step.getStatus() == StepStatus.NOT_STARTED && canStepExecute(step)) {
            step.setStatus(StepStatus.READY);
            stepRepository.save(step);
            log.info("步骤 {} 已解锁，状态变为 READY", step.getId());
        }
    }
    
    @Transactional
    public void updateDependencies(Step step, List<Long> newPrerequisiteIds) {
        log.info("更新步骤 {} 的依赖关系", step.getId());
        
        List<StepDependency> existingDependencies = dependencyRepository.findByStep(step);
        Set<Long> existingPrerequisiteIds = existingDependencies.stream()
                .map(dep -> dep.getPrerequisiteStep().getId())
                .collect(Collectors.toSet());
        
        Set<Long> newPrerequisiteSet = new HashSet<>(newPrerequisiteIds);
        
        for (Long existingId : existingPrerequisiteIds) {
            if (!newPrerequisiteSet.contains(existingId)) {
                removeDependency(step.getId(), existingId);
            }
        }
        
        for (Long newId : newPrerequisiteIds) {
            if (!existingPrerequisiteIds.contains(newId) && !newId.equals(step.getId())) {
                addDependency(step.getId(), newId);
            }
        }
    }
    
    @Transactional
    public StepDependency addDependency(Long stepId, Long prerequisiteStepId) {
        log.info("添加依赖: {} -> {}", stepId, prerequisiteStepId);
        
        if (stepId.equals(prerequisiteStepId)) {
            throw new RuntimeException("步骤不能依赖自己");
        }
        
        if (hasCyclicDependency(stepId, prerequisiteStepId)) {
            throw new RuntimeException("存在循环依赖");
        }
        
        if (dependencyRepository.existsByStepIdAndPrerequisiteStepId(stepId, prerequisiteStepId)) {
            throw new RuntimeException("依赖关系已存在");
        }
        
        Step step = stepRepository.findById(stepId)
                .orElseThrow(() -> new RuntimeException("步骤不存在: " + stepId));
        
        Step prerequisite = stepRepository.findById(prerequisiteStepId)
                .orElseThrow(() -> new RuntimeException("前置步骤不存在: " + prerequisiteStepId));
        
        StepDependency dependency = new StepDependency();
        dependency.setStep(step);
        dependency.setPrerequisiteStep(prerequisite);
        
        StepDependency savedDependency = dependencyRepository.save(dependency);
        
        if (step.getStatus() == StepStatus.READY) {
            if (!canStepExecute(step)) {
                step.setStatus(StepStatus.NOT_STARTED);
                stepRepository.save(step);
            }
        }
        
        return savedDependency;
    }
    
    @Transactional
    public void removeDependency(Long stepId, Long prerequisiteStepId) {
        log.info("移除依赖: {} -> {}", stepId, prerequisiteStepId);
        
        dependencyRepository.findByStepIdAndPrerequisiteStepId(stepId, prerequisiteStepId)
                .ifPresent(dep -> {
                    dependencyRepository.delete(dep);
                    
                    Step step = stepRepository.findById(stepId).orElse(null);
                    if (step != null) {
                        updateStepStatusAndDependents(step);
                    }
                });
    }
    
    private boolean hasCyclicDependency(Long stepId, Long prerequisiteStepId) {
        Set<Long> visited = new HashSet<>();
        Queue<Long> queue = new LinkedList<>();
        queue.add(prerequisiteStepId);
        
        while (!queue.isEmpty()) {
            Long current = queue.poll();
            if (current.equals(stepId)) {
                return true;
            }
            if (visited.contains(current)) {
                continue;
            }
            visited.add(current);
            
            List<StepDependency> dependencies = dependencyRepository.findByStepId(current);
            for (StepDependency dep : dependencies) {
                queue.add(dep.getPrerequisiteStep().getId());
            }
        }
        
        return false;
    }
    
    @Transactional
    public boolean deleteStep(Long id) {
        log.info("删除步骤: {}", id);
        
        return stepRepository.findById(id).map(step -> {
            stepRepository.delete(step);
            return true;
        }).orElse(false);
    }
    
    public List<Step> getExecutableSteps(Long goalId) {
        List<Step> steps = stepRepository.findByGoalIdOrderBySortOrderAsc(goalId);
        return steps.stream()
                .filter(step -> {
                    enrichStep(step);
                    return step.isCanExecute();
                })
                .collect(Collectors.toList());
    }
    
    public List<Step> getNextRecommendedSteps(Long goalId) {
        List<Step> executableSteps = getExecutableSteps(goalId);
        
        return executableSteps.stream()
                .sorted(Comparator.comparingInt(Step::getSortOrder))
                .collect(Collectors.toList());
    }
}