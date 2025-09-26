package com.fitness.activityservices.dto;

import java.time.LocalDateTime;
import java.util.Map;

import com.fitness.activityservices.model.ActivityType;

public class ActivityRequest {

	private String userId;
	private ActivityType type;
	private Integer duration;
	private Integer caloriesBurned;
	private LocalDateTime startTime;
	private Map<String,Object> additionalMatrix;
	public String getUserId() {
		return userId;
	}
	public void setUserId(String userId) {
		this.userId = userId;
	}
	public ActivityType getType() {
		return type;
	}
	public void setType(ActivityType type) {
		this.type = type;
	}
	public Integer getDuration() {
		return duration;
	}
	public void setDuration(Integer duration) {
		this.duration = duration;
	}
	public Integer getCaloriesBurned() {
		return caloriesBurned;
	}
	public void setCaloriesBurned(Integer caloriesBurned) {
		this.caloriesBurned = caloriesBurned;
	}
	public LocalDateTime getStartTime() {
		return startTime;
	}
	public void setStartTime(LocalDateTime startTime) {
		this.startTime = startTime;
	}
	public Map<String, Object> getAdditionalMatrix() {
		return additionalMatrix;
	}
	public void setAdditionalMatrix(Map<String, Object> additionalMatrix) {
		this.additionalMatrix = additionalMatrix;
	}

}
