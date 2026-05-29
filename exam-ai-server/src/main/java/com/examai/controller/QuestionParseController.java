package com.examai.controller;

import com.examai.dto.QuestionParseDTO;
import com.examai.vo.QuestionParseVO;
import com.examai.vo.Result;
import org.springframework.web.bind.annotation.*;
import com.examai.dto.QuestionImportDTO;
import com.examai.service.QuestionService;
import com.examai.entity.Question;
import java.util.ArrayList;
import java.util.List;

@RestController
@RequestMapping("/question")

public class QuestionParseController {
    private final QuestionService questionService;


    public QuestionParseController(QuestionService questionService) {
        this.questionService = questionService;
    }

    @PostMapping("/parse")
    public Result<QuestionParseVO> parse(@RequestBody QuestionParseDTO dto) {

        String text = dto.getText();

        QuestionParseVO vo = new QuestionParseVO();
        List<String> options = new ArrayList<>();

        String[] lines = text.split("\\n");
        StringBuilder question = new StringBuilder();

        for (String line : lines) {
            line = line.trim();

            if (line.matches("^[A-D][\\.、].*")) {
                options.add(line);
            } else {
                question.append(line).append("\n");
            }
        }

        vo.setQuestion(question.toString().trim());
        vo.setOptions(options);

        return Result.success(vo);
    }

    @PostMapping("/import")
    public Result<Void> importQuestion(@RequestBody QuestionImportDTO dto) {
        questionService.importQuestion(dto);
        return Result.success();
    }

    @GetMapping("/list")
    public Result<List<Question>> list() {

        return Result.success(questionService.list());

    }

    @GetMapping("/search")
    public Result<List<Question>> search(@RequestParam String keyword) {
        return Result.success(questionService.search(keyword));
    }

    @PutMapping("/update")
    public Result<Void> update(@RequestBody QuestionImportDTO dto) {
        questionService.updateQuestion(dto);
        return Result.success();
    }

    @DeleteMapping("/delete/{id}")
    public Result<Void> delete(@PathVariable Long id) {
        questionService.deleteQuestion(id);
        return Result.success();
    }
}


