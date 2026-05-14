package com.survey.backend.model;

public class Quota {
    private Long id;
    private Long surveyId;
    private String city;
    private Integer ageMin;
    private Integer ageMax;
    private String gender;
    private Integer total;
    private Integer completed;
    private Integer locked;

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public Long getSurveyId() { return surveyId; }
    public void setSurveyId(Long surveyId) { this.surveyId = surveyId; }
    public String getCity() { return city; }
    public void setCity(String city) { this.city = city; }
    public Integer getAgeMin() { return ageMin; }
    public void setAgeMin(Integer ageMin) { this.ageMin = ageMin; }
    public Integer getAgeMax() { return ageMax; }
    public void setAgeMax(Integer ageMax) { this.ageMax = ageMax; }
    public String getGender() { return gender; }
    public void setGender(String gender) { this.gender = gender; }
    public Integer getTotal() { return total; }
    public void setTotal(Integer total) { this.total = total; }
    public Integer getCompleted() { return completed; }
    public void setCompleted(Integer completed) { this.completed = completed; }
    public Integer getLocked() { return locked; }
    public void setLocked(Integer locked) { this.locked = locked; }

    public Integer getAvailable() {
        return total - completed - locked;
    }

    public boolean isFull() {
        return getAvailable() <= 0;
    }
}
