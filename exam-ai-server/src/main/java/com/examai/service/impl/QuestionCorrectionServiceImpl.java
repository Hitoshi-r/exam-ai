package com.examai.service.impl;

import com.examai.entity.QuestionCorrection;
import com.examai.mapper.QuestionCorrectionMapper;
import com.examai.mapper.QuestionMapper;
import com.examai.service.QuestionCorrectionService;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.util.List;

@Service
public class QuestionCorrectionServiceImpl implements QuestionCorrectionService {

    private final QuestionCorrectionMapper correctionMapper;
    private final QuestionMapper questionMapper;

    public QuestionCorrectionServiceImpl(QuestionCorrectionMapper correctionMapper,
                                         QuestionMapper questionMapper) {
        this.correctionMapper = correctionMapper;
        this.questionMapper = questionMapper;
    }

    @Override
    public void submit(QuestionCorrection correction) {
        if (correction == null || correction.getQuestionId() == null) {
            throw new RuntimeException("题目ID不能为空");
        }
        if (questionMapper.getById(correction.getQuestionId()) == null) {
            throw new RuntimeException("题目不存在");
        }
        if (!StringUtils.hasText(correction.getErrorType())) {
            throw new RuntimeException("错误类型不能为空");
        }
        if (!StringUtils.hasText(correction.getSuggestContent())) {
            throw new RuntimeException("建议内容不能为空");
        }
        correctionMapper.insert(correction);
    }

    @Override
    public List<QuestionCorrection> list() {
        return correctionMapper.list();
    }

    @Override
    public void approve(Long id) {
        ensureExists(id);
        correctionMapper.updateStatus(id, "approved");
    }

    @Override
    public void reject(Long id) {
        ensureExists(id);
        correctionMapper.updateStatus(id, "rejected");
    }

    private void ensureExists(Long id) {
        if (id == null) {
            throw new RuntimeException("纠错ID不能为空");
        }
        if (correctionMapper.getById(id) == null) {
            throw new RuntimeException("纠错记录不存在");
        }
    }
}
