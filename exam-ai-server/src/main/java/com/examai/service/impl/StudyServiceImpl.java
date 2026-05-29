package com.examai.service.impl;

import com.examai.mapper.StudyMapper;
import com.examai.service.StudyService;
import com.examai.vo.StudySummaryVO;
import org.springframework.stereotype.Service;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@Service
public class StudyServiceImpl implements StudyService {

    private final StudyMapper studyMapper;

    public StudyServiceImpl(StudyMapper studyMapper) {
        this.studyMapper = studyMapper;
    }

    @Override
    public StudySummaryVO summary(Long userId) {

        Integer totalWrong = studyMapper.countWrongByUserId(userId);

        List<Map<String, Object>> rows = studyMapper.countWrongBySubject(userId);

        Map<String, Integer> subjectStats = new LinkedHashMap<>();

        for (Map<String, Object> row : rows) {
            String subject = String.valueOf(row.get("subject"));
            Number count = (Number) row.get("count");
            subjectStats.put(subject, count.intValue());
        }

        StudySummaryVO vo = new StudySummaryVO();

        vo.setUserId(userId);
        vo.setTotalWrong(totalWrong);
        vo.setSubjectStats(subjectStats);
        vo.setSuggestion(buildSuggestion(subjectStats, totalWrong));

        return vo;
    }

    private String buildSuggestion(Map<String, Integer> subjectStats, Integer totalWrong) {

        if (totalWrong == null || totalWrong == 0) {
            return "目前没有错题记录，继续保持。";
        }

        if (subjectStats.isEmpty()) {
            return "你目前有错题记录，但还没有明确科目分类，建议完善题目的 subject 字段。";
        }

        String maxSubject = null;
        Integer maxCount = 0;

        for (Map.Entry<String, Integer> entry : subjectStats.entrySet()) {
            if (entry.getValue() > maxCount) {
                maxSubject = entry.getKey();
                maxCount = entry.getValue();
            }
        }

        return "你目前共有 " + totalWrong + " 道错题，其中 " + maxSubject +
                " 错题最多，共 " + maxCount +
                " 道。建议优先复习 " + maxSubject + " 相关知识点，并结合错题本进行二次训练。";
    }
}