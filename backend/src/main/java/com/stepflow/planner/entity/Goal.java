package com.stepflow.planner.entity;

import jakarta.persistence.*;
import lombok.Data;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Data
@Entity
@Table(name = "goals")
public class Goal {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @Column(nullable = false, length = 255)
    private String name;
    
    @Column(length = 2000)
    private String description;
    
    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;
    
    @Column(name = "updated_at")
    private LocalDateTime updatedAt;
    
    @OneToMany(mappedBy = "goal", cascade = CascadeType.ALL, orphanRemoval = true)
    @OrderBy("sortOrder ASC")
    private List<Step> steps = new ArrayList<>();
    
    @Transient
    private double progress;
    
    @Transient
    private int totalSteps;
    
    @Transient
    private int completedSteps;
    
    @PrePersist
    protected void onCreate() {
        createdAt = LocalDateTime.now();
        updatedAt = LocalDateTime.now();
    }
    
    @PreUpdate
    protected void onUpdate() {
        updatedAt = LocalDateTime.now();
    }
    
    public void calculateProgress() {
        if (steps == null || steps.isEmpty()) {
            progress = 0.0;
            totalSteps = 0;
            completedSteps = 0;
            return;
        }
        
        totalSteps = steps.size();
        completedSteps = (int) steps.stream()
                .filter(step -> step.getStatus() == com.stepflow.planner.enums.StepStatus.COMPLETED)
                .count();
        
        progress = (double) completedSteps / totalSteps * 100;
    }
}