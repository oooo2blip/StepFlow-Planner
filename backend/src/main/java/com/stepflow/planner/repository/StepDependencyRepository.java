package com.stepflow.planner.repository;

import com.stepflow.planner.entity.Step;
import com.stepflow.planner.entity.StepDependency;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface StepDependencyRepository extends JpaRepository<StepDependency, Long> {
    List<StepDependency> findByStep(Step step);
    List<StepDependency> findByStepId(Long stepId);
    List<StepDependency> findByPrerequisiteStep(Step prerequisiteStep);
    List<StepDependency> findByPrerequisiteStepId(Long prerequisiteStepId);
    Optional<StepDependency> findByStepIdAndPrerequisiteStepId(Long stepId, Long prerequisiteStepId);
    void deleteByStepIdAndPrerequisiteStepId(Long stepId, Long prerequisiteStepId);
    boolean existsByStepIdAndPrerequisiteStepId(Long stepId, Long prerequisiteStepId);
}