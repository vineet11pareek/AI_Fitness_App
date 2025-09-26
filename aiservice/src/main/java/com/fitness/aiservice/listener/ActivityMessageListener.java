package com.fitness.aiservice.listener;

import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.fitness.aiservice.model.Activity;
import com.fitness.aiservice.repository.RecommendationRepository;
import com.fitness.aiservice.service.ActivityAIService;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Service
@Slf4j
@RequiredArgsConstructor
public class ActivityMessageListener {
	
	@Autowired
	private final ActivityAIService aiService;
	
	@Autowired
	private final RecommendationRepository recommendationRepo;
	
	@RabbitListener(queues = "activity.queue")
	public void processActivity(Activity activity) {
		log.info("Recieved activity for processing: {}", activity.getId());
		log.info("Generate Recommendations: {}", aiService.generateRecommendation(activity));
		recommendationRepo.save(aiService.generateRecommendation(activity));
		
	}

}
