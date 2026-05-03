package com.stepflow.planner.service;

import com.stepflow.planner.dto.GoalCreateRequest;
import com.stepflow.planner.entity.Goal;
import com.stepflow.planner.repository.GoalRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

@Slf4j
@Service
@RequiredArgsConstructor
public class GoalService {
    
    private final GoalRepository goalRepository;
    private final StepService stepService;
    
    public List<Goal> getAllGoals() {
        List<Goal> goals = goalRepository.findAllByOrderByCreatedAtDesc();
        goals.forEach(Goal::calculateProgress);
        return goals;
    }
    
    public Optional<Goal> getGoalById(Long id) {
        Optional<Goal> goalOpt = goalRepository.findById(id);
        goalOpt.ifPresent(Goal::calculateProgress);
        return goalOpt;
    }
    
    @Transactional
    public Goal createGoal(GoalCreateRequest request) {
        log.info("创建目标: {}", request.getName());
        Goal goal = new Goal();
        goal.setName(request.getName());
        goal.setDescription(request.getDescription());
        return goalRepository.save(goal);
    }
    
    @Transactional
    public Optional<Goal> updateGoal(Long id, GoalCreateRequest request) {
        log.info("更新目标: {}", id);
        return goalRepository.findById(id).map(goal -> {
            goal.setName(request.getName());
            goal.setDescription(request.getDescription());
            return goalRepository.save(goal);
        });
    }
    
    @Transactional
    public boolean deleteGoal(Long id) {
        log.info("删除目标: {}", id);
        return goalRepository.findById(id).map(goal -> {
            goalRepository.delete(goal);
            return true;
        }).orElse(false);
    }
    
    public void updateGoalProgress(Goal goal) {
        goal.calculateProgress();
    }
}