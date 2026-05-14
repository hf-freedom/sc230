package com.survey.backend.service;

import com.survey.backend.dto.StartSurveyRequest;
import com.survey.backend.dto.SubmitSurveyRequest;
import com.survey.backend.model.Quota;
import com.survey.backend.model.Submission;
import com.survey.backend.model.Survey;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.Duration;
import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;

@Service
public class SurveyService {

    @Autowired
    private DataStore dataStore;

    public Survey createSurvey(Survey survey) {
        survey.setId(dataStore.generateSurveyId());
        survey.setStatus(Survey.SurveyStatus.DRAFT);
        survey.setCreatedAt(LocalDateTime.now());
        dataStore.surveys.put(survey.getId(), survey);

        if (survey.getQuotas() != null) {
            for (Quota quota : survey.getQuotas()) {
                quota.setId(dataStore.generateQuotaId());
                quota.setSurveyId(survey.getId());
                quota.setCompleted(0);
                quota.setLocked(0);
                dataStore.quotas.put(quota.getId(), quota);
            }
        }

        return survey;
    }

    public Survey publishSurvey(Long surveyId) {
        Survey survey = dataStore.surveys.get(surveyId);
        if (survey == null) {
            throw new RuntimeException("问卷不存在");
        }
        survey.setStatus(Survey.SurveyStatus.PUBLISHED);
        survey.setStartedAt(LocalDateTime.now());
        return survey;
    }

    public List<Survey> getAllSurveys() {
        return new ArrayList<>(dataStore.surveys.values());
    }

    public Survey getSurvey(Long surveyId) {
        return dataStore.surveys.get(surveyId);
    }

    public Map<String, Object> startSurvey(StartSurveyRequest request) {
        Survey survey = dataStore.surveys.get(request.getSurveyId());
        if (survey == null) {
            throw new RuntimeException("问卷不存在");
        }

        if (survey.getStatus() != Survey.SurveyStatus.PUBLISHED) {
            throw new RuntimeException("问卷未发布或已关闭");
        }

        Set<Long> userSurveySubmissions = dataStore.userSubmissions
                .computeIfAbsent(request.getUserId(), k -> new HashSet<>());
        if (userSurveySubmissions.contains(request.getSurveyId())) {
            throw new RuntimeException("您已提交过该问卷");
        }

        Quota matchedQuota = null;
        for (Quota quota : dataStore.quotas.values()) {
            if (quota.getSurveyId().equals(request.getSurveyId())
                    && quota.getCity().equals(request.getCity())
                    && quota.getGender().equals(request.getGender())
                    && request.getAge() >= quota.getAgeMin()
                    && request.getAge() <= quota.getAgeMax()) {
                matchedQuota = quota;
                break;
            }
        }

        if (matchedQuota == null) {
            throw new RuntimeException("未找到匹配的配额");
        }

        if (matchedQuota.isFull()) {
            throw new RuntimeException("该配额已满");
        }

        matchedQuota.setLocked(matchedQuota.getLocked() + 1);

        Submission submission = new Submission();
        submission.setId(dataStore.generateSubmissionId());
        submission.setSurveyId(request.getSurveyId());
        submission.setQuotaId(matchedQuota.getId());
        submission.setUserId(request.getUserId());
        submission.setStartTime(LocalDateTime.now());
        submission.setStatus(Submission.SubmissionStatus.LOCKED);
        dataStore.submissions.put(submission.getId(), submission);

        Map<String, Object> result = new HashMap<>();
        result.put("submissionId", submission.getId());
        result.put("questions", survey.getQuestions());
        result.put("timeLimit", survey.getTimeLimitSeconds());
        return result;
    }

    public Submission submitSurvey(SubmitSurveyRequest request) {
        Submission submission = dataStore.submissions.get(request.getSubmissionId());
        if (submission == null) {
            throw new RuntimeException("提交记录不存在");
        }

        if (submission.getStatus() != Submission.SubmissionStatus.LOCKED) {
            throw new RuntimeException("提交状态异常");
        }

        submission.setSubmitTime(LocalDateTime.now());
        submission.setAnswers(request.getAnswers());
        submission.setDurationSeconds((int) Duration.between(submission.getStartTime(), submission.getSubmitTime()).getSeconds());

        boolean isInvalid = false;
        StringBuilder invalidReason = new StringBuilder();

        if (submission.getDurationSeconds() < 30) {
            isInvalid = true;
            invalidReason.append("答题时间过短;");
        }

        long distinctAnswers = request.getAnswers().stream().distinct().count();
        if (request.getAnswers().size() > 3 && distinctAnswers == 1) {
            isInvalid = true;
            invalidReason.append("选项异常一致;");
        }

        if (isInvalid) {
            submission.setStatus(Submission.SubmissionStatus.INVALID);
            submission.setInvalidReason(invalidReason.toString());
        } else {
            submission.setStatus(Submission.SubmissionStatus.SUBMITTED);
        }

        Quota quota = dataStore.quotas.get(submission.getQuotaId());
        if (quota != null) {
            quota.setLocked(quota.getLocked() - 1);
            if (!isInvalid) {
                quota.setCompleted(quota.getCompleted() + 1);
            }
        }

        dataStore.userSubmissions
                .computeIfAbsent(submission.getUserId(), k -> new HashSet<>())
                .add(submission.getSurveyId());

        checkAndCloseSurveyIfAllQuotasFull(submission.getSurveyId());

        return submission;
    }

    private void checkAndCloseSurveyIfAllQuotasFull(Long surveyId) {
        List<Quota> surveyQuotas = dataStore.quotas.values().stream()
                .filter(q -> q.getSurveyId().equals(surveyId))
                .collect(Collectors.toList());

        boolean allFull = surveyQuotas.stream().allMatch(Quota::isFull);

        if (allFull) {
            Survey survey = dataStore.surveys.get(surveyId);
            if (survey != null && survey.getStatus() == Survey.SurveyStatus.PUBLISHED) {
                survey.setStatus(Survey.SurveyStatus.CLOSED);
                survey.setClosedAt(LocalDateTime.now());
            }
        }
    }

    public void releaseExpiredLocks() {
        LocalDateTime now = LocalDateTime.now();
        List<Submission> toRemove = new ArrayList<>();
        
        for (Submission submission : dataStore.submissions.values()) {
            if (submission.getStatus() == Submission.SubmissionStatus.LOCKED) {
                Survey survey = dataStore.surveys.get(submission.getSurveyId());
                if (survey != null && survey.getTimeLimitSeconds() != null) {
                    LocalDateTime expireTime = submission.getStartTime().plusSeconds(survey.getTimeLimitSeconds() + 60);
                    if (now.isAfter(expireTime)) {
                        Quota quota = dataStore.quotas.get(submission.getQuotaId());
                        if (quota != null) {
                            quota.setLocked(quota.getLocked() - 1);
                            String quotaInfo = quota.getCity() + " | " + quota.getAgeMin() + "-" + quota.getAgeMax() + "岁 | " + quota.getGender();
                            dataStore.releaseLogs.add(0, new DataStore.ReleaseLog(
                                    now,
                                    submission.getUserId(),
                                    quota.getId(),
                                    quotaInfo,
                                    "已释放"
                            ));
                        }
                        toRemove.add(submission);
                    }
                }
            }
        }
        
        for (Submission submission : toRemove) {
            dataStore.submissions.remove(submission.getId());
        }
    }

    public List<DataStore.ReleaseLog> getReleaseLogs(Long surveyId) {
        return dataStore.releaseLogs;
    }

    public Map<String, Object> getSurveyStatistics(Long surveyId) {
        Survey survey = dataStore.surveys.get(surveyId);
        if (survey == null) {
            throw new RuntimeException("问卷不存在");
        }

        List<Submission> surveySubmissions = dataStore.submissions.values().stream()
                .filter(s -> s.getSurveyId().equals(surveyId))
                .collect(Collectors.toList());

        long validCount = surveySubmissions.stream()
                .filter(s -> s.getStatus() == Submission.SubmissionStatus.SUBMITTED)
                .count();

        long invalidCount = surveySubmissions.stream()
                .filter(s -> s.getStatus() == Submission.SubmissionStatus.INVALID)
                .count();

        long lockedCount = surveySubmissions.stream()
                .filter(s -> s.getStatus() == Submission.SubmissionStatus.LOCKED)
                .count();

        double avgDuration = surveySubmissions.stream()
                .filter(s -> s.getDurationSeconds() != null)
                .mapToInt(Submission::getDurationSeconds)
                .average()
                .orElse(0);

        List<Quota> quotas = dataStore.quotas.values().stream()
                .filter(q -> q.getSurveyId().equals(surveyId))
                .collect(Collectors.toList());

        List<Map<String, Object>> quotaStats = new ArrayList<>();
        for (Quota quota : quotas) {
            Map<String, Object> quotaStat = new HashMap<>();
            quotaStat.put("quota", quota);
            quotaStat.put("completionRate", quota.getTotal() > 0 ? (double) quota.getCompleted() / quota.getTotal() : 0);
            quotaStats.add(quotaStat);
        }

        Map<String, Object> result = new HashMap<>();
        result.put("survey", survey);
        result.put("validCount", validCount);
        result.put("invalidCount", invalidCount);
        result.put("lockedCount", lockedCount);
        result.put("avgDuration", avgDuration);
        result.put("quotaStats", quotaStats);
        return result;
    }

    public List<Submission> getSubmissionsBySurvey(Long surveyId) {
        return dataStore.submissions.values().stream()
                .filter(s -> s.getSurveyId().equals(surveyId))
                .collect(Collectors.toList());
    }

    public List<Quota> getQuotasBySurvey(Long surveyId) {
        return dataStore.quotas.values().stream()
                .filter(q -> q.getSurveyId().equals(surveyId))
                .collect(Collectors.toList());
    }
}
