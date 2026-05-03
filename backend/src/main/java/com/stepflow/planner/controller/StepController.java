package com.stepflow.planner.controller;

import com.stepflow.planner.dto.ApiResponse;
import com.stepflow.planner.dto.StepCreateRequest;
import com.stepflow.planner.dto.StepUpdateRequest;
import com.stepflow.planner.entity.Step;
import com.stepflow.planner.service.StepService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/steps")
@RequiredArgsConstructor
public class StepController {
    
    private final StepService stepService;
    
    @GetMapping("/goal/{goalId}")
    public ResponseEntity<ApiResponse<List<Step>>> getStepsByGoalId(@PathVariable Long goalId) {
        List<Step> steps = stepService.getStepsByGoalId(goalId);
        return ResponseEntity.ok(ApiResponse.success(steps));
    }
    
    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<Step>> getStepById(@PathVariable Long id) {
        return stepService.getStepById(id)
                .map(step -> ResponseEntity.ok(ApiResponse.success(step)))
                .orElse(ResponseEntity.notFound().build());
    }
    
    @PostMapping
    public ResponseEntity<ApiResponse<Step>> createStep(@Valid @RequestBody StepCreateRequest request) {
        Step step = stepService.createStep(request);
        return ResponseEntity.ok(ApiResponse.success("步骤创建成功", step));
    }
    
    @PutMapping("/{id}")
    public ResponseEntity<ApiResponse<Step>> updateStep(
            @PathVariable Long id,
            @Valid @RequestBody StepUpdateRequest request) {
        return stepService.updateStep(id, request)
                .map(step -> ResponseEntity.ok(ApiResponse.success("步骤更新成功", step)))
                .orElse(ResponseEntity.notFound().build());
    }
    
    @DeleteMapping("/{id}")
    public ResponseEntity<ApiResponse<Void>> deleteStep(@PathVariable Long id) {
        if (stepService.deleteStep(id)) {
            return ResponseEntity.ok(ApiResponse.success("步骤删除成功", null));
        }
        return ResponseEntity.notFound().build();
    }
    
    @PostMapping("/{stepId}/dependencies")
    public ResponseEntity<ApiResponse<Void>> addDependency(
            @PathVariable Long stepId,
            @RequestBody Map<String, Long> body) {
        Long prerequisiteStepId = body.get("prerequisiteStepId");
        if (prerequisiteStepId == null) {
            return ResponseEntity.badRequest().body(ApiResponse.error("prerequisiteStepId 不能为空"));
        }
        try {
            stepService.addDependency(stepId, prerequisiteStepId);
            return ResponseEntity.ok(ApiResponse.success("依赖添加成功", null));
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(ApiResponse.error(e.getMessage()));
        }
    }
    
    @DeleteMapping("/{stepId}/dependencies/{prerequisiteStepId}")
    public ResponseEntity<ApiResponse<Void>> removeDependency(
            @PathVariable Long stepId,
            @PathVariable Long prerequisiteStepId) {
        stepService.removeDependency(stepId, prerequisiteStepId);
        return ResponseEntity.ok(ApiResponse.success("依赖移除成功", null));
    }
    
    @GetMapping("/executable/goal/{goalId}")
    public ResponseEntity<ApiResponse<List<Step>>> getExecutableSteps(@PathVariable Long goalId) {
        List<Step> steps = stepService.getExecutableSteps(goalId);
        return ResponseEntity.ok(ApiResponse.success(steps));
    }
    
    @GetMapping("/recommended/goal/{goalId}")
    public ResponseEntity<ApiResponse<List<Step>>> getNextRecommendedSteps(@PathVariable Long goalId) {
        List<Step> steps = stepService.getNextRecommendedSteps(goalId);
        return ResponseEntity.ok(ApiResponse.success(steps));
    }
}