package com.examai.controller;

import com.examai.dto.PracticeRecordDTO;
import com.examai.entity.Question;
import com.examai.service.PracticeService;
import com.examai.utils.UserContext;
import com.examai.vo.PracticeHistoryVO;
import com.examai.vo.PracticeStatsVO;
import com.examai.vo.Result;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/practice")
public class PracticeController {

    private final PracticeService practiceService;

    public PracticeController(PracticeService practiceService) {
        this.practiceService = practiceService;
    }

    /**
     * 提交练题答案
     * userId 从 JWT 中获取，不再从前端传
     */
    @PostMapping("/submit")
    public Result<Map<String, Object>> submit(@RequestBody PracticeRecordDTO dto) {
        return Result.success(practiceService.submit(dto));
    }

    /**
     * 我的练题历史
     */
    @GetMapping("/history")
    public Result<List<PracticeHistoryVO>> history() {
        Long userId = UserContext.getUserId();

        if (userId == null) {
            throw new RuntimeException("用户未登录");
        }

        return Result.success(practiceService.history(userId));
    }

    /**
     * 我的练题统计
     */
    @GetMapping("/stats")
    public Result<PracticeStatsVO> stats() {
        Long userId = UserContext.getUserId();

        if (userId == null) {
            throw new RuntimeException("用户未登录");
        }

        return Result.success(practiceService.stats(userId));
    }

    /**
     * 我的智能推荐练习
     */
    @GetMapping("/recommend")
    public Result<List<Question>> recommend() {
        Long userId = UserContext.getUserId();

        if (userId == null) {
            throw new RuntimeException("用户未登录");
        }

        return Result.success(practiceService.recommend(userId));
    }
}