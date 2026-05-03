package com.stepflow.planner.repository;

import com.stepflow.planner.entity.Goal;
import com.stepflow.planner.entity.Step;
import com.stepflow.planner.enums.StepStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface StepRepository extends JpaRepository<Step, Long> {
    List<Step> findByGoalOrderBySortOrderAsc(Goal goal);
    List<Step> findByGoalIdOrderBySortOrderAsc(Long goalId);
    Optional<Step> findByGoalIdAndSortOrder(Long goalId, Integer sortOrder);
    List<Step> findByGoalIdAndStatus(Long goalId, StepStatus status);
    List<Step> findByStatus(StepStatus status);
}