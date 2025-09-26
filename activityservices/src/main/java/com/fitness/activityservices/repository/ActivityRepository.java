package com.fitness.activityservices.repository;

import java.util.List;

import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.stereotype.Repository;

import com.fitness.activityservices.model.Activity;

@Repository
public interface ActivityRepository extends MongoRepository<Activity, String> {

	List<Activity> findByUserId(String userId);

}
