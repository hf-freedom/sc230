package com.survey.backend.task;

import com.survey.backend.service.SurveyService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

@Component
public class QuotaReleaseTask {

    @Autowired
    private SurveyService surveyService;

    @Scheduled(fixedRate = 30000)
    public void releaseExpiredLocks() {
        surveyService.releaseExpiredLocks();
    }
}
