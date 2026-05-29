package com.examai.controller;

import com.examai.vo.Result;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class HomeController {

    @GetMapping("/api/health")
    public Result<String> home() {
        return Result.success("Exam AI Server is running.");
    }
}