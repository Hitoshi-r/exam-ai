package com.examai.controller;

import com.examai.dto.QuestionParseDTO;
import com.examai.vo.QuestionParseVO;
import com.examai.vo.Result;
import com.examai.vo.WordImportResultVO;
import org.springframework.web.bind.annotation.*;
import com.examai.dto.QuestionImportDTO;
import com.examai.service.QuestionService;
import com.examai.service.WordQuestionImportService;
import com.examai.entity.Question;
import org.springframework.web.multipart.MultipartFile;
import java.util.ArrayList;
import java.util.List;

@RestController
@RequestMapping("/question")

public class QuestionParseController {
    private final QuestionService questionService;
    private final WordQuestionImportService wordQuestionImportService;


    public QuestionParseController(QuestionService questionService, WordQuestionImportService wordQuestionImportService) {
        this.questionService = questionService;
        this.wordQuestionImportService = wordQuestionImportService;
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

    @PostMapping("/import-word")
    public Result<WordImportResultVO> importWord(
            @RequestParam("file") MultipartFile file,
            @RequestParam(value = "subject", required = false) String subject,
            @RequestParam(value = "difficulty", required = false, defaultValue = "medium") String difficulty,
            @RequestParam(value = "type", required = false) String type
    ) throws Exception {
        return Result.success(wordQuestionImportService.importFromWord(file, subject, difficulty, type));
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

