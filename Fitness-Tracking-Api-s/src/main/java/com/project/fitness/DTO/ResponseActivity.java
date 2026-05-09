package com.project.fitness.DTO;

import com.project.fitness.model.ActivityType;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.Map;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class ResponseActivity {
    private String id;
    private ActivityType type;
    private Map<String,Object> additionalMetrics;
    private String user;
    private Integer duration;
    private Integer caloriesBurned;
    private LocalDateTime startTime ;
    private LocalDateTime createdAt ;
    private LocalDateTime updatedAt ;
}
