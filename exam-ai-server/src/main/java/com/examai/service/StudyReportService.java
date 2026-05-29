package com.examai.service;

import com.examai.vo.StudyReportVO;

public interface StudyReportService {

    StudyReportVO generateReport(Long userId);
}