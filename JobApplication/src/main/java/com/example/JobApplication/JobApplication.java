package com.example.JobApplication;

import org.slf4j.*;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication
public class JobApplication {

	private static final Logger logger = LoggerFactory.getLogger(JobApplication.class);

	public static void main(String[] args)
	{
		SpringApplication.run(JobApplication.class, args);
		logger.info("Job Application Spring Boot app has started successfully.");
	}
	
    
}