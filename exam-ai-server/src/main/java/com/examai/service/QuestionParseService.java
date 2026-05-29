package com.examai.service;

import com.examai.entity.Question;

public interface QuestionParseService {

    Question parseSingleQuestion(String rawText);
}