package com.fitness.userservice;

import java.util.TimeZone;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.client.discovery.EnableDiscoveryClient;

@SpringBootApplication
@EnableDiscoveryClient
public class UserserviceApplication {

	public static void main(String[] args) {
		System.out.println("************************************************"+TimeZone.getDefault().getID());
		SpringApplication.run(UserserviceApplication.class, args);
	}

}
