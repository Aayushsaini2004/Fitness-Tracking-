package com.project.fitness.Controller;

import com.project.fitness.DTO.RequestRecommendation;
import com.project.fitness.DTO.ResponseRecommendation;
import com.project.fitness.Repository.RecommendationRepository;
import com.project.fitness.Service.RecommendationService;
import com.project.fitness.model.Recommendation;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/recommendation")
public class RecommendationController {
    private final RecommendationService recommendation;

    @PostMapping("/generate")
    public ResponseEntity<ResponseRecommendation> generateRecommendation(@RequestBody RequestRecommendation request){
        return ResponseEntity.ok(recommendation.generateRecommendation(request));
    }

    @GetMapping("/user/{userId}")
    public ResponseEntity<List<ResponseRecommendation>> getUserRecommendation(
            @PathVariable("userId") String User_Id
    ){
        return ResponseEntity.ok(recommendation.getUserRecommendations(User_Id));
    }

    @GetMapping("/activity/{activityId}")
    public ResponseEntity<List<ResponseRecommendation>> getActivityRecommendation(
            @PathVariable("activityId") String Activity_Id
    ){
        return ResponseEntity.ok(recommendation.getActivityRecommendations(Activity_Id));
    }

}
