package com.examai.service;

import com.examai.dto.AiChatDTO;
import com.examai.dto.AiSolveDTO;
import com.examai.entity.AiChat;
import com.examai.vo.AiChatVO;
import com.examai.vo.AiSolveVO;

import java.util.List;
import java.util.Map;

public interface AiService {

    AiSolveVO solve(AiSolveDTO dto);

    String analyzeWrongReason(String questionText,
                              String options,
                              String userAnswer,
                              String correctAnswer,
                              String reason,
                              String analysis);

    String generateStudySuggestion(Map<String, Integer> subjectStats, Integer totalWrong);

    AiChatVO chat(AiChatDTO dto);

    List<AiChat> listChatByUserId(Long userId);
}