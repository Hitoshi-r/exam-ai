package com.examai.service.impl;

import com.examai.mapper.StudyReportMapper;
import com.examai.service.AiService;
import com.examai.service.StudyReportService;
import com.examai.vo.StudyReportVO;
import org.springframework.stereotype.Service;

import java.util.*;

@Service
public class StudyReportServiceImpl implements StudyReportService {

    private final StudyReportMapper reportMapper;
    private final AiService aiService;

    public StudyReportServiceImpl(StudyReportMapper reportMapper, AiService aiService) {
        this.reportMapper = reportMapper;
        this.aiService = aiService;
    }

    @Override
    public StudyReportVO generateReport(Long userId) {
        Integer totalWrong = reportMapper.countWrongByUserId(userId);
        List<Map<String,Object>> subjects = reportMapper.countWrongBySubject(userId);
        List<Map<String,Object>> dates = reportMapper.countWrongByDate(userId);

        Map<String,Integer> subjectStats = new LinkedHashMap<>();
        for(Map<String,Object> row : subjects){
            String subject = String.valueOf(row.get("subject"));
            Number count = (Number) row.get("count");
            subjectStats.put(subject,count.intValue());
        }

        List<StudyReportVO.TrendVO> trend = new ArrayList<>();
        for(Map<String,Object> row : dates){
            StudyReportVO.TrendVO t = new StudyReportVO.TrendVO();
            t.setDate(String.valueOf(row.get("date")));
            Number c = (Number) row.get("count");
            t.setWrongCount(c.intValue());
            trend.add(t);
        }

        StudyReportVO report = new StudyReportVO();
        report.setUserId(userId);
        report.setTotalWrong(totalWrong);
        report.setSubjectStats(subjectStats);
        report.setTrend(trend);

        // 调用 AI 生成学习建议
        String suggestion = aiService.generateStudySuggestion(subjectStats, totalWrong);
        report.setSuggestion(suggestion);

        return report;
    }
}