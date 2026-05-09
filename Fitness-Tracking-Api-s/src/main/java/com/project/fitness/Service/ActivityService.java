package com.project.fitness.Service;

import com.project.fitness.DTO.RequestActivity;
import com.project.fitness.DTO.ResponseActivity;
import com.project.fitness.Repository.ActivityRepository;
import com.project.fitness.Repository.UserRepository;
import com.project.fitness.model.Activity;
import com.project.fitness.model.User;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class ActivityService {
    private final ActivityRepository activityRepository;
    private final UserRepository userRepository;

    public ResponseActivity trackActivity(RequestActivity request) {
        User user=userRepository.findById(request.getUser())
                .orElseThrow(()->new RuntimeException("Invalid id:"+request.getUser()));
        Activity activity=Activity.builder()
                .type(request.getType())
                .additionalMetrics(request.getAdditionalMetrics())
                .user(user)
                .caloriesBurned(request.getCaloriesBurned())
                .startTime(request.getStartTime())
                .duration(request.getDuration())
                .build();
       Activity saveactvity= activityRepository.save(activity);
       return mapToResponse(saveactvity);
    }

    private ResponseActivity mapToResponse(Activity saveactvity) {
        ResponseActivity response=new ResponseActivity();
        response.setId(saveactvity.getId());
        response.setType(saveactvity.getType());
        response.setUser(saveactvity.getUser().getId());
        response.setDuration(saveactvity.getDuration());
        response.setCaloriesBurned(saveactvity.getCaloriesBurned());
        response.setStartTime(response.getStartTime());
        response.setAdditionalMetrics(saveactvity.getAdditionalMetrics());
        response.setCreatedAt(saveactvity.getCreatedAt());
        response.setUpdatedAt(saveactvity.getUpdatedAt());
        return response;
    }

    public List<ResponseActivity> gettrackActivity(String userId) {
        List<Activity> activity=activityRepository.findByUserId(userId);
        return activity.stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());
    }


}
