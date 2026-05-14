package com.survey.backend;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableScheduling;

@SpringBootApplication
@EnableScheduling
public class SurveyBackendApplication {
    public static void main(String[] args) {
        SpringApplication.run(SurveyBackendApplication.class, args);
    }
}
