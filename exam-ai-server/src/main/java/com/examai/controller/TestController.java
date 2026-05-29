package com.examai.controller;

import com.examai.vo.Result;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class TestController {

    @GetMapping("/test/me")
    public Result<String> me(HttpServletRequest request) {

        Object userId = request.getAttribute("userId");
        Object username = request.getAttribute("username");

        return Result.success(
                "当前用户ID：" + userId +
                        "，用户名：" + username
        );
    }
}