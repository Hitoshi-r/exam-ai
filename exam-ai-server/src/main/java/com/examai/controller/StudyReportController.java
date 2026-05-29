package com.examai.controller;

import com.examai.service.StudyReportService;
import com.examai.utils.UserContext;
import com.examai.vo.Result;
import com.examai.vo.StudyReportVO;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/study")
public class StudyReportController {

    private final StudyReportService reportService;

    public StudyReportController(StudyReportService reportService) {
        this.reportService = reportService;
    }

    @GetMapping("/report")
    public Result<StudyReportVO> report() {
        Long userId = requireUserId();
        return Result.success(reportService.generateReport(userId));
    }

    private Long requireUserId() {
        Long userId = UserContext.getUserId();
        if (userId == null) {
            throw new RuntimeException("用户未登录");
        }
        return userId;
    }
}
