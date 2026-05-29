package com.examai.vo;

import java.util.List;
import java.util.Map;

public class StudyReportVO {

    private Long userId;

    private Integer totalWrong;

    private Map<String, Integer> subjectStats;

    private List<TrendVO> trend;

    private String suggestion;

    // getter / setter
    public Long getUserId() { return userId; }
    public void setUserId(Long userId) { this.userId = userId; }

    public Integer getTotalWrong() { return totalWrong; }
    public void setTotalWrong(Integer totalWrong) { this.totalWrong = totalWrong; }

    public Map<String, Integer> getSubjectStats() { return subjectStats; }
    public void setSubjectStats(Map<String, Integer> subjectStats) { this.subjectStats = subjectStats; }

    public List<TrendVO> getTrend() { return trend; }
    public void setTrend(List<TrendVO> trend) { this.trend = trend; }

    public String getSuggestion() { return suggestion; }
    public void setSuggestion(String suggestion) { this.suggestion = suggestion; }

    // 内部类表示日期-错题数量
    public static class TrendVO {
        private String date;
        private Integer wrongCount;

        public String getDate() { return date; }
        public void setDate(String date) { this.date = date; }

        public Integer getWrongCount() { return wrongCount; }
        public void setWrongCount(Integer wrongCount) { this.wrongCount = wrongCount; }
    }
}