package com.examai.entity;

import java.time.LocalDateTime;

public class Question {

    // 主键ID
    private Long id;

    // 题目内容
    private String questionText;

    // 题型
    // single 单选
    // multiple 多选
    // judge 判断
    // fill 填空
    // essay 简答
    private String type;

    // 选项（JSON格式）
    // 例如：
    // ["A.Java","B.Python","C.C++","D.Go"]
    private String options;

    // 正确答案
    private String answer;

    // 题目解析
    private String analysis;

    // 科目
    private String subject;

    // 难度
    // easy / medium / hard
    private String difficulty;

    // OCR原始文本
    // 后期用于纠错
    private String rawText;

    // OCR识别置信度
    private Double ocrScore;

    // AI生成解析
    private String aiAnalysis;

    // 知识点
    // JSON数组
    // ["Java基础","关键字"]
    private String knowledgePoints;

    // 创建时间
    private LocalDateTime createdTime;

    // 更新时间
    private LocalDateTime updatedTime;

    // 是否删除
    private Integer deleted;

    // ======================
    // getter / setter
    // ======================

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getQuestionText() {
        return questionText;
    }

    public void setQuestionText(String questionText) {
        this.questionText = questionText;
    }

    public String getType() {
        return type;
    }

    public void setType(String type) {
        this.type = type;
    }

    public String getOptions() {
        return options;
    }

    public void setOptions(String options) {
        this.options = options;
    }

    public String getAnswer() {
        return answer;
    }

    public void setAnswer(String answer) {
        this.answer = answer;
    }

    public String getAnalysis() {
        return analysis;
    }

    public void setAnalysis(String analysis) {
        this.analysis = analysis;
    }

    public String getSubject() {
        return subject;
    }

    public void setSubject(String subject) {
        this.subject = subject;
    }

    public String getDifficulty() {
        return difficulty;
    }

    public void setDifficulty(String difficulty) {
        this.difficulty = difficulty;
    }

    public String getRawText() {
        return rawText;
    }

    public void setRawText(String rawText) {
        this.rawText = rawText;
    }

    public Double getOcrScore() {
        return ocrScore;
    }

    public void setOcrScore(Double ocrScore) {
        this.ocrScore = ocrScore;
    }

    public String getAiAnalysis() {
        return aiAnalysis;
    }

    public void setAiAnalysis(String aiAnalysis) {
        this.aiAnalysis = aiAnalysis;
    }

    public String getKnowledgePoints() {
        return knowledgePoints;
    }

    public void setKnowledgePoints(String knowledgePoints) {
        this.knowledgePoints = knowledgePoints;
    }

    public LocalDateTime getCreatedTime() {
        return createdTime;
    }

    public void setCreatedTime(LocalDateTime createdTime) {
        this.createdTime = createdTime;
    }

    public LocalDateTime getUpdatedTime() {
        return updatedTime;
    }

    public void setUpdatedTime(LocalDateTime updatedTime) {
        this.updatedTime = updatedTime;
    }

    public Integer getDeleted() {
        return deleted;
    }

    public void setDeleted(Integer deleted) {
        this.deleted = deleted;
    }
}