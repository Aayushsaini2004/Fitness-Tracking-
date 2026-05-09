package com.project.fitness.Service;

import com.project.fitness.DTO.RequestRecommendation;
import com.project.fitness.DTO.ResponseRecommendation;
import com.project.fitness.Repository.ActivityRepository;
import com.project.fitness.Repository.RecommendationRepository;
import com.project.fitness.Repository.UserRepository;
import com.project.fitness.model.Activity;
import com.project.fitness.model.Recommendation;
import com.project.fitness.model.User;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class RecommendationService {
   private final RecommendationRepository recommendation;
   private final UserRepository userRepository;
   private final ActivityRepository activityRepository;


    public ResponseRecommendation generateRecommendation(RequestRecommendation resquest) {
        User user=userRepository.findById(resquest.getUser())
                .orElseThrow(()->new RuntimeException("Invalid id:"+resquest.getUser()));

        Activity activity= activityRepository.findById(resquest.getActivity())
                .orElseThrow(()->new RuntimeException("Invalid Type: "+resquest.getActivity()));
        Recommendation recommend=Recommendation.builder()
                .type(resquest.getType())
                .user(user)
                .activity(activity)
                .recommendation(resquest.getRecommendation())
                .improvements(resquest.getImprovements())
                .suggestions(resquest.getSuggestions())
                .safety(resquest.getSafety())
                .build();
        Recommendation recomm=recommendation.save(recommend);
        return mapToResponse(recomm);
    }

    private ResponseRecommendation mapToResponse(Recommendation request) {
        ResponseRecommendation response=new ResponseRecommendation();
        response.setId(request.getId());
        response.setRecommendation(request.getRecommendation());
        response.setType(request.getType());
        response.setImprovements(request.getImprovements());
        response.setSuggestions(request.getSuggestions());
        response.setSafety(request.getSafety());
        response.setActivity(request.getActivity());
        response.setUser(request.getUser());
        response.setCreatedAt(request.getCreatedAt());
        response.setUpdatedAt(request.getUpdatedAt());
        return response;
    }

    public List<ResponseRecommendation> getUserRecommendations(String userId) {
        List<Recommendation> UserRecomm=recommendation.findByUserId(userId);
        return UserRecomm.stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());
    }

    public List<ResponseRecommendation> getActivityRecommendations(String Activity_Id) {
        List<Recommendation> ActivityRecomm=recommendation.findByActivityId(Activity_Id);
        return ActivityRecomm.stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());
    }
}
