package com.examai.service;

import com.examai.entity.QuestionCorrection;

import java.util.List;

public interface QuestionCorrectionService {
    void submit(QuestionCorrection correction);

    List<QuestionCorrection> list();

    void approve(Long id);

    void reject(Long id);
}
