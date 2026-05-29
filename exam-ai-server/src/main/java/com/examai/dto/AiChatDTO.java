package com.examai.dto;

public class AiChatDTO {

    //private Long userId;
    private Long questionId;
    private String message;

   // public Long getUserId() {
        //return userId;
    //}

    //public void setUserId(Long userId) {
        //this.userId = userId;
    //}

    public Long getQuestionId() {
        return questionId;
    }

    public void setQuestionId(Long questionId) {
        this.questionId = questionId;
    }

    public String getMessage() {
        return message;
    }

    public void setMessage(String message) {
        this.message = message;
    }
}