package com.examai.service.impl;

import com.examai.dto.QuestionImportDTO;
import com.examai.service.QuestionService;
import com.examai.service.WordQuestionImportService;
import com.examai.vo.WordImportResultVO;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.apache.poi.hwpf.HWPFDocument;
import org.apache.poi.hwpf.extractor.WordExtractor;
import org.apache.poi.xwpf.usermodel.XWPFDocument;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.InputStream;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

@Service
public class WordQuestionImportServiceImpl implements WordQuestionImportService {

    private static final Pattern QUESTION_START_PATTERN =
            Pattern.compile("^(?:\\d+[\\.、)）]\\s*|[一二三四五六七八九十]+[\\.、)）]\\s*).+");
    private static final Pattern OPTION_PATTERN = Pattern.compile("^([A-Ha-h])[\\.、)）:]\\s*(.+)$");
    private static final Pattern ANSWER_PATTERN =
            Pattern.compile("^(?:答案|正确答案|参考答案)[:：\\s]*([A-Ha-h多对错正确错误√×]+).*$");
    private static final Pattern ANALYSIS_PATTERN = Pattern.compile("^(?:解析|答案解析|说明)[:：\\s]*(.*)$");

    private final QuestionService questionService;
    private final ObjectMapper objectMapper;

    public WordQuestionImportServiceImpl(QuestionService questionService, ObjectMapper objectMapper) {
        this.questionService = questionService;
        this.objectMapper = objectMapper;
    }

    @Override
    public WordImportResultVO importFromWord(MultipartFile file, String subject, String difficulty, String type) throws Exception {
        if (file == null || file.isEmpty()) {
            throw new IllegalArgumentException("请选择 Word 文件");
        }

        String filename = file.getOriginalFilename() == null ? "" : file.getOriginalFilename().toLowerCase(Locale.ROOT);
        if (!filename.endsWith(".doc") && !filename.endsWith(".docx")) {
            throw new IllegalArgumentException("仅支持 .doc 或 .docx 文件");
        }

        String text = filename.endsWith(".doc") ? readDoc(file) : readDocx(file);
        List<List<String>> blocks = splitBlocks(text);

        WordImportResultVO result = new WordImportResultVO();
        result.setTotal(blocks.size());

        int index = 1;
        for (List<String> block : blocks) {
            try {
                QuestionImportDTO dto = parseBlock(block, subject, difficulty, type);
                questionService.importQuestion(dto);
                result.getImported().add(dto);
                result.setSuccessCount(result.getSuccessCount() + 1);
            } catch (Exception e) {
                result.getErrors().add("第 " + index + " 题：" + e.getMessage());
                result.setFailedCount(result.getFailedCount() + 1);
            }
            index++;
        }

        return result;
    }

    private String readDocx(MultipartFile file) throws Exception {
        try (InputStream inputStream = file.getInputStream();
             XWPFDocument document = new XWPFDocument(inputStream)) {
            StringBuilder builder = new StringBuilder();
            document.getParagraphs().forEach(paragraph -> builder.append(paragraph.getText()).append("\n"));
            document.getTables().forEach(table -> table.getRows().forEach(row ->
                    row.getTableCells().forEach(cell -> builder.append(cell.getText()).append("\n"))));
            return builder.toString();
        }
    }

    private String readDoc(MultipartFile file) throws Exception {
        try (InputStream inputStream = file.getInputStream();
             HWPFDocument document = new HWPFDocument(inputStream);
             WordExtractor extractor = new WordExtractor(document)) {
            return extractor.getText();
        }
    }

    private List<List<String>> splitBlocks(String text) {
        List<List<String>> blocks = new ArrayList<>();
        List<String> current = new ArrayList<>();

        for (String rawLine : text.split("\\R")) {
            String line = normalizeLine(rawLine);
            if (line.isBlank()) {
                addBlock(blocks, current);
                current = new ArrayList<>();
                continue;
            }

            if (!current.isEmpty() && QUESTION_START_PATTERN.matcher(line).matches() && containsAnswer(current)) {
                addBlock(blocks, current);
                current = new ArrayList<>();
            }

            current.add(line);
        }

        addBlock(blocks, current);
        return blocks;
    }

    private void addBlock(List<List<String>> blocks, List<String> current) {
        if (current.stream().anyMatch(line -> !line.isBlank())) {
            blocks.add(new ArrayList<>(current));
        }
    }

    private boolean containsAnswer(List<String> lines) {
        return lines.stream().anyMatch(line -> ANSWER_PATTERN.matcher(line).matches());
    }

    private String normalizeLine(String line) {
        return line == null ? "" : line.replace('\u00A0', ' ').trim();
    }

    private QuestionImportDTO parseBlock(List<String> lines, String subject, String difficulty, String type) throws Exception {
        List<String> questionLines = new ArrayList<>();
        List<String> options = new ArrayList<>();
        List<String> analysisLines = new ArrayList<>();
        String answer = "";
        boolean inAnalysis = false;

        for (String line : lines) {
            Matcher optionMatcher = OPTION_PATTERN.matcher(line);
            Matcher answerMatcher = ANSWER_PATTERN.matcher(line);
            Matcher analysisMatcher = ANALYSIS_PATTERN.matcher(line);

            if (analysisMatcher.matches()) {
                inAnalysis = true;
                String analysis = analysisMatcher.group(1).trim();
                if (!analysis.isBlank()) {
                    analysisLines.add(analysis);
                }
            } else if (answerMatcher.matches()) {
                answer = normalizeAnswer(answerMatcher.group(1));
            } else if (optionMatcher.matches()) {
                options.add(optionMatcher.group(1).toUpperCase(Locale.ROOT) + ". " + optionMatcher.group(2).trim());
            } else if (inAnalysis) {
                analysisLines.add(line);
            } else {
                questionLines.add(line.replaceFirst("^(?:\\d+[\\.、)）]\\s*|[一二三四五六七八九十]+[\\.、)）]\\s*)", ""));
            }
        }

        String questionText = String.join("\n", questionLines).trim();
        if (questionText.isBlank()) {
            throw new IllegalArgumentException("未识别到题干");
        }
        if (answer.isBlank()) {
            throw new IllegalArgumentException("未识别到答案，请使用“答案：A”格式");
        }

        QuestionImportDTO dto = new QuestionImportDTO();
        dto.setQuestionText(questionText);
        dto.setType(resolveType(type, options, answer));
        dto.setOptions(objectMapper.writeValueAsString(options));
        dto.setAnswer(answer);
        dto.setAnalysis(String.join("\n", analysisLines).trim());
        dto.setSubject(isBlank(subject) ? "未分类" : subject.trim());
        dto.setDifficulty(isBlank(difficulty) ? "medium" : difficulty.trim());
        dto.setRawText(String.join("\n", lines));
        dto.setAiAnalysis(dto.getAnalysis());
        dto.setKnowledgePoints("[]");
        return dto;
    }

    private String normalizeAnswer(String answer) {
        String normalized = answer.trim()
                .replace("正确", "T")
                .replace("错误", "F")
                .replace("对", "T")
                .replace("错", "F")
                .replace("√", "T")
                .replace("×", "F")
                .replaceAll("[^A-Ha-hTF]", "");
        return normalized.toUpperCase(Locale.ROOT);
    }

    private String resolveType(String type, List<String> options, String answer) {
        if (!isBlank(type)) {
            return type.trim();
        }
        if (options.isEmpty()) {
            return "judge";
        }
        return answer.length() > 1 ? "multiple" : "single";
    }

    private boolean isBlank(String value) {
        return value == null || value.trim().isEmpty();
    }
}
