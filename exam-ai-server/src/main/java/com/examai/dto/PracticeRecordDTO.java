package com.examai.dto;

public class PracticeRecordDTO {
    //private Long userId;
    private Long questionId;
    private String userAnswer;
    private Integer duration; // 秒

    // getter / setter
    //public Long getUserId() { return userId; }
    //public void setUserId(Long userId) { this.userId = userId; }

    public Long getQuestionId() { return questionId; }
    public void setQuestionId(Long questionId) { this.questionId = questionId; }

    public String getUserAnswer() { return userAnswer; }
    public void setUserAnswer(String userAnswer) { this.userAnswer = userAnswer; }

    public Integer getDuration() { return duration; }
    public void setDuration(Integer duration) { this.duration = duration; }
}