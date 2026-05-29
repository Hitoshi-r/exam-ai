package com.examai.service.impl;

import com.examai.entity.WrongQuestion;
import com.examai.mapper.WrongQuestionMapper;
import com.examai.service.AiService;
import com.examai.service.WrongQuestionService;
import com.examai.vo.WrongQuestionDetailVO;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class WrongQuestionServiceImpl implements WrongQuestionService {

    private final WrongQuestionMapper wrongQuestionMapper;
    private final AiService aiService;

    public WrongQuestionServiceImpl(WrongQuestionMapper wrongQuestionMapper,
                                    AiService aiService) {
        this.wrongQuestionMapper = wrongQuestionMapper;
        this.aiService = aiService;
    }

    @Override
    public void addOrUpdate(WrongQuestion wrongQuestion) {
        WrongQuestion exist = wrongQuestionMapper.getByUserIdAndQuestionId(
                wrongQuestion.getUserId(),
                wrongQuestion.getQuestionId()
        );

        if (exist != null) {
            exist.setUserAnswer(wrongQuestion.getUserAnswer());
            exist.setCorrectAnswer(wrongQuestion.getCorrectAnswer());
            exist.setReason(wrongQuestion.getReason());
            exist.setDeleted(0);
            wrongQuestionMapper.update(exist);
        } else {
            wrongQuestionMapper.insert(wrongQuestion);
        }
    }

    @Override
    public List<WrongQuestion> listByUserId(Long userId) {
        return wrongQuestionMapper.listByUserId(userId);
    }

    @Override
    public List<WrongQuestionDetailVO> listDetailByUserId(Long userId) {
        return wrongQuestionMapper.listDetailByUserId(userId);
    }

    @Override
    public void deleteById(Long id, Long userId) {
        int affected = wrongQuestionMapper.deleteByIdAndUserId(id, userId);
        if (affected == 0) {
            throw new RuntimeException("错题不存在或无权操作");
        }
    }

    @Override
    public String generateAiRecommendation(Long id, Long userId) {
        WrongQuestionDetailVO detail = wrongQuestionMapper.getDetailByIdAndUserId(id, userId);

        if (detail == null) {
            throw new RuntimeException("错题不存在或无权操作");
        }

        String recommendation = aiService.analyzeWrongReason(
                detail.getQuestionText(),
                detail.getOptions(),
                detail.getUserAnswer(),
                detail.getCorrectAnswer(),
                detail.getReason(),
                detail.getAnalysis()
        );

        WrongQuestion wrongQuestion = new WrongQuestion();
        wrongQuestion.setId(id);
        wrongQuestion.setRecommendation(recommendation);

        int affected = wrongQuestionMapper.updateRecommendationByUserId(wrongQuestion, userId);
        if (affected == 0) {
            throw new RuntimeException("错题不存在或无权操作");
        }

        return recommendation;
    }
}
