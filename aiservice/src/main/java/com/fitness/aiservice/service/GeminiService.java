package com.fitness.aiservice.service;

import java.util.Map;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.WebClient;

@Service
public class GeminiService {
	
	private final WebClient webClient;
	
	@Value(value = "${gemini.api.url}")
	String geminiApiUrl;
	
	@Value(value = "${gemini.api.key}")
	String geminiApiKey;

	public GeminiService(WebClient.Builder webClientBuilder) {
		this.webClient = webClientBuilder.build();
	}
	
	public String getAnswer(String prompt) {
		Map<String, Object> requestBody = Map.of(
				"contents", new Object[] {
						Map.of("parts", new Object[] {
								Map.of("text",prompt)
						})
				});
		
		String responsee = webClient.post()
				.uri(geminiApiUrl)
				.header("Content-Type", "application/json")
				.header("X-goog-api-key", geminiApiKey)
				.bodyValue(requestBody)
				.retrieve()
				.onStatus(status -> status.is4xxClientError() || status.is5xxServerError(), 
	                     response -> response.bodyToMono(String.class)
	                         .map(errorBody -> new RuntimeException("API Error: " + errorBody)))
				.bodyToMono(String.class)
				.block();
		
		return responsee;
	}
	
	
	
	

}
