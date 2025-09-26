package com.fitness.aiservice.service;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

import org.springframework.stereotype.Service;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fitness.aiservice.model.Activity;
import com.fitness.aiservice.model.Recommendation;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Service
@Slf4j
@RequiredArgsConstructor
public class ActivityAIService {
	
	private final GeminiService geminiService;
	
	public Recommendation generateRecommendation(Activity activity) {
		String prompt = createPromptForActivity(activity);
		String aiResponse = geminiService.getAnswer(prompt);
		log.info("RESPONSE FROM AI: {}", aiResponse);
		return processAIresponse(aiResponse, activity);
	}
	
	private Recommendation processAIresponse(String aiResponse, Activity activity) {
		try {
			ObjectMapper mapper = new ObjectMapper();
			JsonNode rootNode = mapper.readTree(aiResponse);
			
			 String textContent = rootNode.path("candidates")
						                     .path(0)
						                     .path("content")
						                     .path("parts")
						                     .path(0)
						                     .path("text")
						                     .asText()
						                     .replaceAll("```json\\n", "")
						                     .replaceAll("\\n```", "")
						                     .trim();
			 
			 JsonNode textNode = mapper.readTree(textContent);
			 log.info("PARSED RESPONSE FROM AI: {}", textContent);
			 return Recommendation.builder()
					 .activityId(activity.getId())
					 .userId(activity.getUserId())
					 .activityType(activity.getType())
					 .improvements(extractImprovements(textNode.path("improvements")))
					 .recommendation(extractAnalysisText(textNode.path("analysis")))
					 .safety(extractSafety(textNode.path("safety")))
					 .suggestions(extractSuggestions(textNode.path("suggestions")))
					 .creayedAt(LocalDateTime.now())
					 .build();
			
		}catch(Exception e) {
			 throw new RuntimeException("Failed to parse Gemini response", e);
		}
	}
	
    private String extractAnalysisText(JsonNode analysisNode) {
        StringBuilder analysisBuilder = new StringBuilder();
        
        if (analysisNode.has("overall")) {
            analysisBuilder.append("Overall: ").append(analysisNode.get("overall").asText()).append("\n\n");
        }
        if (analysisNode.has("pace")) {
            analysisBuilder.append("Pace: ").append(analysisNode.get("pace").asText()).append("\n\n");
        }
        if (analysisNode.has("heartRate")) {
            analysisBuilder.append("Heart Rate: ").append(analysisNode.get("heartRate").asText()).append("\n\n");
        }
        if (analysisNode.has("caloriesBurned")) {
            analysisBuilder.append("Calories Burned: ").append(analysisNode.get("caloriesBurned").asText());
        }
        
        return analysisBuilder.toString().trim();
    }

    private List<String> extractImprovements(JsonNode improvementsNode) {
        List<String> improvements = new ArrayList<>();
        
        if (improvementsNode.isArray()) {
            for (JsonNode improvement : improvementsNode) {
                if (improvement.has("area") && improvement.has("recommendation")) {
                	 String formatted = String.format("%s: %s", 
                			 improvement.get("area").asText(),
                			 improvement.get("recommendation").asText());
                	 	improvements.add(formatted);
                }
            }
        }
        
        return improvements;
    }

    private List<String> extractSuggestions(JsonNode suggestionsNode) {
        List<String> suggestions = new ArrayList<>();
        
        if (suggestionsNode.isArray()) {
            for (JsonNode suggestion : suggestionsNode) {
                if (suggestion.has("workout") && suggestion.has("description")) {
                    String formatted = String.format("%s: %s", 
                        suggestion.get("workout").asText(),
                        suggestion.get("description").asText());
                    suggestions.add(formatted);
                }
            }
        }
        
        return suggestions;
    }

    private List<String> extractSafety(JsonNode safetyNode) {
        List<String> safety = new ArrayList<>();
        
        if (safetyNode.isArray()) {
            for (JsonNode safetyTip : safetyNode) {
                safety.add(safetyTip.asText());
            }
        }
        
        return safety;
    }

	private String createPromptForActivity(Activity activity) {
		return String.format("""
				Analyze this fitness activity and provide detailed recommendations in the following EXACT JSON format:
				{
					analysis":	{
						"overall": "Overall analysis here", 
						"pace": "Pace analysis here", 
						"heartRate": "Heart rate analysis here", 
						"caloriesBurned": "Calories analysis here"
					},
					"improvements": [
						{
							"area": "Area Name",
							"recommendation": "Detailed Recommendation"
						}
					],
					"suggestions": [
						{
							"workout": "Workout Name",
							"description": "deatiled workout description"
						}
					],
					"safety": [
						"Safety point 1",
						"Safety point 2"
					]
				}
				Analyze this activity:
				Activity type: %s
				Duration: %d minuts
				Calories Burned: %d
				Additional Matrics: %s
				
				provide detailed analysis focusing on performance, improvements, next workout suggestions, and safety guidlines.
				Ensure the response follows the EXACT JSON format shown above.
				""",
				activity.getType(),
				activity.getDuration(),
				activity.getCaloriesBurned(),
				activity.getAdditionalMatrix()
				);
	}

}
