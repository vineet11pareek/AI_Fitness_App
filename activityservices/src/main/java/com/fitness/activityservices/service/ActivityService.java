package com.fitness.activityservices.service;

import java.util.List;
import java.util.stream.Collectors;

import org.springframework.amqp.AmqpException;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import com.fitness.activityservices.dto.ActivityRequest;
import com.fitness.activityservices.dto.ActivityResponse;
import com.fitness.activityservices.model.Activity;
import com.fitness.activityservices.repository.ActivityRepository;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Service
@RequiredArgsConstructor
@Slf4j
public class ActivityService {
	
	
	private final ActivityRepository activityRepository;
	private final UserValidateService userValidateService;
	private final RabbitTemplate rabbitTemplate;
	
	@Value("${rabbitmq.exchange.name}")
	private String exchange;
	@Value(value = "${rabbitmq.routing.key}")
	private String routingKey;

	public ActivityResponse trackActivity(ActivityRequest request) {
		
		if(!userValidateService.getUserValidate(request.getUserId())) {
			throw new RuntimeException("User not found");
		}
		Activity activity = Activity.builder()
			    .userId(request.getUserId())
			    .type(request.getType())
			    .duration(request.getDuration())
			    .caloriesBurned(request.getCaloriesBurned())
			    .additionalMatrix(request.getAdditionalMatrix())
			    .startTime(request.getStartTime())
			    .build();
		Activity savedActivity = activityRepository.save(activity);
		try {
			rabbitTemplate.convertAndSend(exchange, routingKey, savedActivity);
		} catch (AmqpException e) {
			log.error("Failed to publish activity to RabbitMq", e);
		}
		return mapToResponse(savedActivity);
	}
	
	private ActivityResponse mapToResponse(Activity activity) {
		ActivityResponse activityResponse = new ActivityResponse();
		activityResponse.setId(activity.getId());
		activityResponse.setUserId(activity.getUserId());
		activityResponse.setAdditionalMatrix(activity.getAdditionalMatrix());
		activityResponse.setCaloriesBurned(activity.getCaloriesBurned());
		activityResponse.setCreatedAt(activity.getCreatedAt());
		activityResponse.setDuration(activity.getDuration());
		activityResponse.setStartTime(activity.getStartTime());
		activityResponse.setType(activity.getType());
		activityResponse.setUpdatedAt(activity.getUpdatedAt());
		return activityResponse;
	}

	public List<ActivityResponse> getUserActivity(String userId) {
		List<Activity> userActivities = activityRepository.findByUserId(userId);
		return userActivities.stream().map(this :: mapToResponse).collect(Collectors.toList());
	}

	public ActivityResponse getActivity(String activityId) {
		return activityRepository.findById(activityId).map(this::mapToResponse).orElseThrow();
		
	}

}
