package com.survey.backend.service;

import com.survey.backend.model.Quota;
import com.survey.backend.model.Submission;
import com.survey.backend.model.Survey;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;

@Component
public class DataStore {
    public final Map<Long, Survey> surveys = new ConcurrentHashMap<>();
    public final Map<Long, Quota> quotas = new ConcurrentHashMap<>();
    public final Map<Long, Submission> submissions = new ConcurrentHashMap<>();
    public final Map<String, Set<Long>> userSubmissions = new ConcurrentHashMap<>();
    public final List<ReleaseLog> releaseLogs = new ArrayList<>();

    public Long generateSurveyId() {
        return System.currentTimeMillis();
    }

    public Long generateQuotaId() {
        return System.currentTimeMillis() + new Random().nextInt(1000);
    }

    public Long generateSubmissionId() {
        return System.currentTimeMillis() + new Random().nextInt(10000);
    }

    public static class ReleaseLog {
        private LocalDateTime time;
        private String userId;
        private Long quotaId;
        private String quotaInfo;
        private String result;

        public ReleaseLog(LocalDateTime time, String userId, Long quotaId, String quotaInfo, String result) {
            this.time = time;
            this.userId = userId;
            this.quotaId = quotaId;
            this.quotaInfo = quotaInfo;
            this.result = result;
        }

        public LocalDateTime getTime() { return time; }
        public String getUserId() { return userId; }
        public Long getQuotaId() { return quotaId; }
        public String getQuotaInfo() { return quotaInfo; }
        public String getResult() { return result; }
    }
}
