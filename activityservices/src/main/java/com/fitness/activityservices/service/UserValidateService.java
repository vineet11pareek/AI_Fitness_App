package com.fitness.activityservices.service;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.WebClient;
import org.springframework.web.reactive.function.client.WebClientResponseException;

import lombok.extern.slf4j.Slf4j;

@Service
@Slf4j
public class UserValidateService {
	@Autowired
	private WebClient userServicewebClient;
	
	public Boolean getUserValidate(String userId) {
		log.info("Calling user validate service for userId: {userId}", userId);
		try {
			return userServicewebClient.get()
					.uri("/api/user/{userId}/validate", userId)
					.retrieve()
					.bodyToMono(Boolean.class)
					.block();
		} catch (WebClientResponseException e) {
			if(e.getStatusCode()== HttpStatus.NOT_FOUND)
				throw new RuntimeException("User not found " +userId);
			else if(e.getStatusCode()== HttpStatus.BAD_REQUEST)
				throw new RuntimeException("Invalid request" +userId);
		}
		return null;
	}

}
