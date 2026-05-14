package com.survey.backend.controller;

import com.survey.backend.dto.StartSurveyRequest;
import com.survey.backend.dto.SubmitSurveyRequest;
import com.survey.backend.model.Quota;
import com.survey.backend.model.Submission;
import com.survey.backend.model.Survey;
import com.survey.backend.service.SurveyService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/surveys")
public class SurveyController {

    @Autowired
    private SurveyService surveyService;

    @PostMapping
    public ResponseEntity<Survey> createSurvey(@RequestBody Survey survey) {
        return ResponseEntity.ok(surveyService.createSurvey(survey));
    }

    @PostMapping("/{id}/publish")
    public ResponseEntity<Survey> publishSurvey(@PathVariable Long id) {
        return ResponseEntity.ok(surveyService.publishSurvey(id));
    }

    @GetMapping
    public ResponseEntity<List<Survey>> getAllSurveys() {
        return ResponseEntity.ok(surveyService.getAllSurveys());
    }

    @GetMapping("/{id}")
    public ResponseEntity<Survey> getSurvey(@PathVariable Long id) {
        Survey survey = surveyService.getSurvey(id);
        if (survey == null) {
            return ResponseEntity.notFound().build();
        }
        return ResponseEntity.ok(survey);
    }

    @PostMapping("/start")
    public ResponseEntity<?> startSurvey(@RequestBody StartSurveyRequest request) {
        try {
            return ResponseEntity.ok(surveyService.startSurvey(request));
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(Map.of("message", e.getMessage()));
        }
    }

    @PostMapping("/submit")
    public ResponseEntity<?> submitSurvey(@RequestBody SubmitSurveyRequest request) {
        try {
            return ResponseEntity.ok(surveyService.submitSurvey(request));
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(Map.of("message", e.getMessage()));
        }
    }

    @GetMapping("/{id}/statistics")
    public ResponseEntity<Map<String, Object>> getSurveyStatistics(@PathVariable Long id) {
        try {
            return ResponseEntity.ok(surveyService.getSurveyStatistics(id));
        } catch (RuntimeException e) {
            return ResponseEntity.notFound().build();
        }
    }

    @GetMapping("/{id}/submissions")
    public ResponseEntity<List<Submission>> getSubmissions(@PathVariable Long id) {
        return ResponseEntity.ok(surveyService.getSubmissionsBySurvey(id));
    }

    @GetMapping("/{id}/quotas")
    public ResponseEntity<List<Quota>> getSurveyQuotas(@PathVariable Long id) {
        return ResponseEntity.ok(surveyService.getQuotasBySurvey(id));
    }

    @GetMapping("/{id}/release-logs")
    public ResponseEntity<?> getReleaseLogs(@PathVariable Long id) {
        return ResponseEntity.ok(surveyService.getReleaseLogs(id));
    }
}
