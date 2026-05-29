package com.examai.controller;

import com.examai.dto.AiSolveDTO;
import com.examai.service.AiService;
import com.examai.vo.AiSolveVO;
import com.examai.vo.Result;
import org.springframework.web.bind.annotation.*;
import com.examai.dto.AiChatDTO;
import com.examai.vo.AiChatVO;

import com.examai.entity.AiChat;
import com.examai.utils.UserContext;
import java.util.List;


@RestController
@RequestMapping("/ai")
public class AiController {

    private final AiService aiService;

    public AiController(AiService aiService) {
        this.aiService = aiService;
    }

    @PostMapping("/solve")
    public Result<AiSolveVO> solve(@RequestBody AiSolveDTO dto) {

        return Result.success(aiService.solve(dto));

    }
    @PostMapping("/chat")
    public Result<AiChatVO> chat(@RequestBody AiChatDTO dto) {
        return Result.success(aiService.chat(dto));
    }

    @GetMapping("/chat/list")
    public Result<List<AiChat>> listChat() {
        Long userId = UserContext.getUserId();
        return Result.success(aiService.listChatByUserId(userId));
    }
}