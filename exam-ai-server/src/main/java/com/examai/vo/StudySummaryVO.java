package com.examai.vo;

import java.util.Map;

public class StudySummaryVO {

    private Long userId;

    private Integer totalWrong;

    private Map<String, Integer> subjectStats;

    private String suggestion;

    public Long getUserId() {
        return userId;
    }

    public void setUserId(Long userId) {
        this.userId = userId;
    }

    public Integer getTotalWrong() {
        return totalWrong;
    }

    public void setTotalWrong(Integer totalWrong) {
        this.totalWrong = totalWrong;
    }

    public Map<String, Integer> getSubjectStats() {
        return subjectStats;
    }

    public void setSubjectStats(Map<String, Integer> subjectStats) {
        this.subjectStats = subjectStats;
    }

    public String getSuggestion() {
        return suggestion;
    }

    public void setSuggestion(String suggestion) {
        this.suggestion = suggestion;
    }
}