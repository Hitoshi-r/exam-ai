package com.examai.controller;

import com.examai.entity.WrongQuestion;
import com.examai.service.WrongQuestionService;
import com.examai.utils.UserContext;
import com.examai.vo.Result;
import com.examai.vo.WrongQuestionDetailVO;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/wrong")
public class WrongQuestionController {

    private final WrongQuestionService wrongQuestionService;

    public WrongQuestionController(WrongQuestionService wrongQuestionService) {
        this.wrongQuestionService = wrongQuestionService;
    }

    @PostMapping("/add")
    public Result<Void> add(@RequestBody WrongQuestion wrongQuestion) {
        Long userId = requireUserId();
        wrongQuestion.setUserId(userId);
        wrongQuestionService.addOrUpdate(wrongQuestion);
        return Result.success();
    }

    @GetMapping("/list")
    public Result<List<WrongQuestion>> list() {
        Long userId = requireUserId();
        return Result.success(wrongQuestionService.listByUserId(userId));
    }

    @GetMapping("/list/detail")
    public Result<List<WrongQuestionDetailVO>> listDetail() {
        Long userId = requireUserId();
        return Result.success(wrongQuestionService.listDetailByUserId(userId));
    }

    @PostMapping("/ai-reason/{id}")
    public Result<String> aiReason(@PathVariable Long id) {
        Long userId = requireUserId();
        String recommendation = wrongQuestionService.generateAiRecommendation(id, userId);
        return Result.success(recommendation);
    }

    @DeleteMapping("/delete/{id}")
    public Result<Void> delete(@PathVariable Long id) {
        Long userId = requireUserId();
        wrongQuestionService.deleteById(id, userId);
        return Result.success();
    }

    private Long requireUserId() {
        Long userId = UserContext.getUserId();
        if (userId == null) {
            throw new RuntimeException("用户未登录");
        }
        return userId;
    }
}
