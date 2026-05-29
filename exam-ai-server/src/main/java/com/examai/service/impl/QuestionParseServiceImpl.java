package com.examai.service.impl;

import com.examai.entity.Question;
import com.examai.service.QuestionParseService;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

@Service
public class QuestionParseServiceImpl implements QuestionParseService {

    @Override
    public Question parseSingleQuestion(String rawText) {

        Question question = new Question();

        question.setRawText(rawText);
        question.setType("single");
        question.setDifficulty("medium");

        String[] lines = rawText.split("\\r?\\n");

        StringBuilder questionText = new StringBuilder();
        List<String> options = new ArrayList<>();

        for (String line : lines) {
            line = line.trim();

            if (line.isEmpty()) {
                continue;
            }

            if (line.matches("^[A-Da-d][\\.、．].*")) {
                options.add(line);
            } else {
                questionText.append(line).append("\n");
            }
        }

        question.setQuestionText(questionText.toString().trim());
        question.setOptions(toJsonArray(options));

        return question;
    }

    private String toJsonArray(List<String> list) {
        StringBuilder sb = new StringBuilder();
        sb.append("[");

        for (int i = 0; i < list.size(); i++) {
            sb.append("\"")
                    .append(list.get(i).replace("\"", "\\\""))
                    .append("\"");

            if (i < list.size() - 1) {
                sb.append(",");
            }
        }

        sb.append("]");
        return sb.toString();
    }
}