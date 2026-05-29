package com.examai.controller;

import com.examai.service.StudyService;
import com.examai.utils.UserContext;
import com.examai.vo.Result;
import com.examai.vo.StudySummaryVO;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/study")
public class StudyController {

    private final StudyService studyService;

    public StudyController(StudyService studyService) {
        this.studyService = studyService;
    }

    @GetMapping("/summary")
    public Result<StudySummaryVO> summary() {
        Long userId = requireUserId();
        return Result.success(studyService.summary(userId));
    }

    private Long requireUserId() {
        Long userId = UserContext.getUserId();
        if (userId == null) {
            throw new RuntimeException("用户未登录");
        }
        return userId;
    }
}
