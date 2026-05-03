package com.stepflow.planner.dto;

import com.stepflow.planner.enums.StepStatus;
import jakarta.validation.constraints.Size;
import lombok.Data;

import java.util.ArrayList;
import java.util.List;

@Data
public class StepUpdateRequest {
    
    @Size(max = 255, message = "步骤名称不能超过255个字符")
    private String name;
    
    @Size(max = 2000, message = "描述不能超过2000个字符")
    private String description;
    
    private StepStatus status;
    
    private Integer sortOrder;
    
    private List<Long> prerequisiteStepIds = new ArrayList<>();
}