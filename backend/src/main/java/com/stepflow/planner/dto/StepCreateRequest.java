package com.stepflow.planner.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Data;

import java.util.ArrayList;
import java.util.List;

@Data
public class StepCreateRequest {
    
    @NotNull(message = "目标ID不能为空")
    private Long goalId;
    
    @NotBlank(message = "步骤名称不能为空")
    @Size(max = 255, message = "步骤名称不能超过255个字符")
    private String name;
    
    @Size(max = 2000, message = "描述不能超过2000个字符")
    private String description;
    
    private Integer sortOrder;
    
    private List<Long> prerequisiteStepIds = new ArrayList<>();
}