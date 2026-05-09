package com.project.fitness.Controller;

import com.project.fitness.DTO.RequestActivity;
import com.project.fitness.DTO.RequestUser;
import com.project.fitness.DTO.ResponseActivity;
import com.project.fitness.DTO.ResponseUser;
import com.project.fitness.Service.ActivityService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/activities")
@RequiredArgsConstructor
public class AcitivityController {
    private final ActivityService activityService;
    @PostMapping("/")
    public ResponseEntity<ResponseActivity> trackActivity(@RequestBody RequestActivity request){
        return ResponseEntity.ok(activityService.trackActivity(request));
    }


    @GetMapping("/")
    public ResponseEntity<List<ResponseActivity>> trackActivity(@RequestHeader(value = "x-user") String userId){
        return ResponseEntity.ok(activityService.gettrackActivity(userId));
    }
}
