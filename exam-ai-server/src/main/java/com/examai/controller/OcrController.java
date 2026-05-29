package com.examai.controller;

import com.examai.dto.AiSolveDTO;
import com.examai.entity.Question;
import com.examai.mapper.QuestionMapper;
import com.examai.service.AiService;
import com.examai.service.OcrService;
import com.examai.service.QuestionParseService;
import com.examai.vo.AiSolveVO;
import com.examai.vo.OcrImportAiVO;
import com.examai.vo.Result;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

@RestController
@RequestMapping("/ocr")
public class OcrController {

    private final OcrService ocrService;
    private final QuestionParseService questionParseService;
    private final AiService aiService;
    private final QuestionMapper questionMapper;

    public OcrController(
            OcrService ocrService,
            QuestionParseService questionParseService,
            AiService aiService,
            QuestionMapper questionMapper
    ) {
        this.ocrService = ocrService;
        this.questionParseService = questionParseService;
        this.aiService = aiService;
        this.questionMapper = questionMapper;
    }

    @PostMapping("/upload")
    public Result<String> upload(@RequestParam("file") MultipartFile file) throws Exception {

        String text = ocrService.recognize(file);

        return Result.success(text);
    }

    @PostMapping("/import-ai")
    public Result<OcrImportAiVO> importAi(
            @RequestParam("file") MultipartFile file,
            @RequestParam(value = "subject", required = false) String subject
    ) throws Exception {

        // 1. OCR识别
        String rawText = ocrService.recognize(file);

        // 2. 结构化
        Question question = questionParseService.parseSingleQuestion(rawText);

        if (subject != null && !subject.isEmpty()) {
            question.setSubject(subject);
        }

        // 3. 先入库
        questionMapper.insert(question);

        // 4. 调用 AI 答题
        AiSolveDTO aiSolveDTO = new AiSolveDTO();
        aiSolveDTO.setQuestionText(question.getQuestionText());
        aiSolveDTO.setOptions(question.getOptions());
        aiSolveDTO.setSubject(question.getSubject());

        AiSolveVO aiResult = aiService.solve(aiSolveDTO);

        // 5. 更新 AI 结果
        question.setAnswer(aiResult.getAnswer());
        question.setAnalysis(aiResult.getAnalysis());
        question.setAiAnalysis(aiResult.getAnalysis());
        question.setKnowledgePoints(aiResult.getKnowledgePoints());

        questionMapper.updateAiResult(question);

        // 6. 返回给前端
        OcrImportAiVO vo = new OcrImportAiVO();
        vo.setRawText(rawText);
        vo.setQuestionText(question.getQuestionText());
        vo.setType(question.getType());
        vo.setOptions(question.getOptions());
        vo.setAnswer(question.getAnswer());
        vo.setAnalysis(question.getAnalysis());
        vo.setKnowledgePoints(question.getKnowledgePoints());

        return Result.success(vo);
    }
    @PostMapping("/import-ai/batch")
    public Result<java.util.List<OcrImportAiVO>> importAiBatch(
            @RequestParam("file") MultipartFile file,
            @RequestParam(value = "subject", required = false) String subject
    ) throws Exception {
        OcrImportAiVO one = importAi(file, subject).getData();
        java.util.List<OcrImportAiVO> list = new java.util.ArrayList<>();
        list.add(one);
        return Result.success(list);
    }

}