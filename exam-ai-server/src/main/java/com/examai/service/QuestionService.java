package com.examai.service;

import com.examai.dto.QuestionImportDTO;
import com.examai.entity.Question;

import java.util.List;

public interface QuestionService {

    void importQuestion(QuestionImportDTO dto);

    List<Question> list();

    List<Question> search(String keyword);

    void updateQuestion(QuestionImportDTO dto);

    void deleteQuestion(Long id);
}
