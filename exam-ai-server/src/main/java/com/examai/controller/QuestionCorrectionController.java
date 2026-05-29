package com.examai.controller;

import com.examai.entity.QuestionCorrection;
import com.examai.service.QuestionCorrectionService;
import com.examai.utils.UserContext;
import com.examai.vo.Result;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/question/correction")
public class QuestionCorrectionController {

    private final QuestionCorrectionService correctionService;

    public QuestionCorrectionController(QuestionCorrectionService correctionService) {
        this.correctionService = correctionService;
    }

    @PostMapping("/submit")
    public Result<Void> submit(@RequestBody QuestionCorrection correction) {
        Long userId = UserContext.getUserId();
        if (userId == null) {
            throw new RuntimeException("用户未登录");
        }
        correction.setUserId(userId);
        correctionService.submit(correction);
        return Result.success();
    }

    @GetMapping("/list")
    public Result<List<QuestionCorrection>> list() {
        return Result.success(correctionService.list());
    }

    @PostMapping("/approve/{id}")
    public Result<Void> approve(@PathVariable Long id) {
        correctionService.approve(id);
        return Result.success();
    }

    @PostMapping("/reject/{id}")
    public Result<Void> reject(@PathVariable Long id) {
        correctionService.reject(id);
        return Result.success();
    }
}
