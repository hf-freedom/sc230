package com.survey.backend.dto;

import java.util.List;

public class SubmitSurveyRequest {
    private Long submissionId;
    private List<String> answers;

    public Long getSubmissionId() { return submissionId; }
    public void setSubmissionId(Long submissionId) { this.submissionId = submissionId; }
    public List<String> getAnswers() { return answers; }
    public void setAnswers(List<String> answers) { this.answers = answers; }
}
