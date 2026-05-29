package com.examai.service.impl;

import com.examai.dto.QuestionImportDTO;
import com.examai.entity.Question;
import com.examai.mapper.QuestionMapper;
import com.examai.service.QuestionService;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.util.List;

@Service
public class QuestionServiceImpl implements QuestionService {

    private final QuestionMapper questionMapper;

    public QuestionServiceImpl(QuestionMapper questionMapper) {
        this.questionMapper = questionMapper;
    }

    @Override
    public void importQuestion(QuestionImportDTO dto) {
        Question question = toQuestion(dto);
        if (!StringUtils.hasText(question.getQuestionText())) {
            throw new RuntimeException("题目内容不能为空");
        }
        if (!StringUtils.hasText(question.getAnswer())) {
            throw new RuntimeException("答案不能为空");
        }
        fillDefaults(question);
        questionMapper.insert(question);
    }

    @Override
    public List<Question> list() {
        return questionMapper.list();
    }

    @Override
    public List<Question> search(String keyword) {
        if (!StringUtils.hasText(keyword)) {
            return questionMapper.list();
        }
        return questionMapper.search(keyword.trim());
    }

    @Override
    public void updateQuestion(QuestionImportDTO dto) {
        if (dto == null || dto.getId() == null) {
            throw new RuntimeException("题目ID不能为空");
        }
        Question old = questionMapper.getById(dto.getId());
        if (old == null) {
            throw new RuntimeException("题目不存在");
        }
        Question question = toQuestion(dto);
        fillDefaults(question);
        questionMapper.update(question);
    }

    @Override
    public void deleteQuestion(Long id) {
        if (id == null) {
            throw new RuntimeException("题目ID不能为空");
        }
        questionMapper.deleteById(id);
    }

    private Question toQuestion(QuestionImportDTO dto) {
        if (dto == null) {
            throw new RuntimeException("题目参数不能为空");
        }
        Question question = new Question();
        question.setId(dto.getId());
        question.setQuestionText(dto.getQuestionText());
        question.setType(dto.getType());
        question.setOptions(dto.getOptions());
        question.setAnswer(dto.getAnswer());
        question.setAnalysis(dto.getAnalysis());
        question.setSubject(dto.getSubject());
        question.setDifficulty(dto.getDifficulty());
        question.setRawText(dto.getRawText());
        question.setOcrScore(dto.getOcrScore());
        question.setAiAnalysis(dto.getAiAnalysis());
        question.setKnowledgePoints(dto.getKnowledgePoints());
        return question;
    }

    private void fillDefaults(Question question) {
        if (!StringUtils.hasText(question.getType())) {
            question.setType("single");
        }
        if (!StringUtils.hasText(question.getDifficulty())) {
            question.setDifficulty("medium");
        }
        if (!StringUtils.hasText(question.getOptions())) {
            question.setOptions("[]");
        }
        if (!StringUtils.hasText(question.getKnowledgePoints())) {
            question.setKnowledgePoints("[]");
        }
    }
}
