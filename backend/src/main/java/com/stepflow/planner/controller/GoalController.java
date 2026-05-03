package com.stepflow.planner.controller;

import com.stepflow.planner.dto.ApiResponse;
import com.stepflow.planner.dto.GoalCreateRequest;
import com.stepflow.planner.entity.Goal;
import com.stepflow.planner.service.GoalService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/goals")
@RequiredArgsConstructor
public class GoalController {
    
    private final GoalService goalService;
    
    @GetMapping
    public ResponseEntity<ApiResponse<List<Goal>>> getAllGoals() {
        List<Goal> goals = goalService.getAllGoals();
        return ResponseEntity.ok(ApiResponse.success(goals));
    }
    
    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<Goal>> getGoalById(@PathVariable Long id) {
        return goalService.getGoalById(id)
                .map(goal -> ResponseEntity.ok(ApiResponse.success(goal)))
                .orElse(ResponseEntity.notFound().build());
    }
    
    @PostMapping
    public ResponseEntity<ApiResponse<Goal>> createGoal(@Valid @RequestBody GoalCreateRequest request) {
        Goal goal = goalService.createGoal(request);
        return ResponseEntity.ok(ApiResponse.success("目标创建成功", goal));
    }
    
    @PutMapping("/{id}")
    public ResponseEntity<ApiResponse<Goal>> updateGoal(
            @PathVariable Long id,
            @Valid @RequestBody GoalCreateRequest request) {
        return goalService.updateGoal(id, request)
                .map(goal -> ResponseEntity.ok(ApiResponse.success("目标更新成功", goal)))
                .orElse(ResponseEntity.notFound().build());
    }
    
    @DeleteMapping("/{id}")
    public ResponseEntity<ApiResponse<Void>> deleteGoal(@PathVariable Long id) {
        if (goalService.deleteGoal(id)) {
            return ResponseEntity.ok(ApiResponse.success("目标删除成功", null));
        }
        return ResponseEntity.notFound().build();
    }
}