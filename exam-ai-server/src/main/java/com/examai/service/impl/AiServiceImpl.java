package com.examai.service.impl;

import com.examai.config.AiConfig;
import com.examai.dto.AiChatDTO;
import com.examai.dto.AiSolveDTO;
import com.examai.entity.AiChat;
import com.examai.entity.Question;
import com.examai.mapper.AiChatMapper;
import com.examai.mapper.QuestionMapper;
import com.examai.service.AiService;
import com.examai.utils.UserContext;
import com.examai.vo.AiChatVO;
import com.examai.vo.AiSolveVO;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.http.*;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
public class AiServiceImpl implements AiService {

    private final AiConfig aiConfig;
    private final QuestionMapper questionMapper;
    private final AiChatMapper aiChatMapper;
    private final ObjectMapper objectMapper = new ObjectMapper();

    public AiServiceImpl(AiConfig aiConfig,
                         QuestionMapper questionMapper,
                         AiChatMapper aiChatMapper) {
        this.aiConfig = aiConfig;
        this.questionMapper = questionMapper;
        this.aiChatMapper = aiChatMapper;
    }

    /**
     * AI 自动答题
     */
    @Override
    public AiSolveVO solve(AiSolveDTO dto) {
        try {
            String prompt = """
                    你是一个专业 AI 老师，请根据题目作答。

                    要求：
                    1. 只返回 JSON
                    2. 不要返回 markdown
                    3. 不要解释 JSON 外的任何内容
                    4. answer 只返回选项字母，例如 A
                    5. analysis 返回详细解析
                    6. knowledgePoints 返回知识点数组

                    返回格式：
                    {
                      "answer": "A",
                      "analysis": "解析内容",
                      "knowledgePoints": ["知识点1", "知识点2"]
                    }

                    题目：
                    %s

                    选项：
                    %s

                    科目：
                    %s
                    """.formatted(
                    dto.getQuestionText(),
                    dto.getOptions(),
                    dto.getSubject()
            );

            String responseBody = callAiRaw(prompt);

            return parseAiResponse(responseBody);

        } catch (Exception e) {
            e.printStackTrace();

            AiSolveVO vo = new AiSolveVO();
            vo.setAnswer("AI调用失败");
            vo.setAnalysis(e.getMessage());
            vo.setKnowledgePoints("[]");

            return vo;
        }
    }

    /**
     * 解析 AI 自动答题返回结果
     */
    private AiSolveVO parseAiResponse(String responseBody) throws Exception {
        JsonNode root = objectMapper.readTree(responseBody);

        String content = root
                .path("choices")
                .get(0)
                .path("message")
                .path("content")
                .asText();

        content = content
                .replace("```json", "")
                .replace("```", "")
                .trim();

        JsonNode aiJson = objectMapper.readTree(content);

        AiSolveVO vo = new AiSolveVO();
        vo.setAnswer(aiJson.path("answer").asText());
        vo.setAnalysis(aiJson.path("analysis").asText());
        vo.setKnowledgePoints(aiJson.path("knowledgePoints").toString());

        return vo;
    }

    /**
     * AI 错因分析
     */
    @Override
    public String analyzeWrongReason(String questionText,
                                     String options,
                                     String userAnswer,
                                     String correctAnswer,
                                     String reason,
                                     String analysis) {
        try {
            String prompt = """
                    你是一名专业 AI 学习辅导老师，请根据学生的错题信息，分析学生为什么做错，并给出复习建议。

                    要求：
                    1. 用中文回答
                    2. 不要超过 300 字
                    3. 先说明错因
                    4. 再给出复习建议
                    5. 语言要适合学生理解

                    题目：
                    %s

                    选项：
                    %s

                    学生答案：
                    %s

                    正确答案：
                    %s

                    学生自己填写的原因：
                    %s

                    原题解析：
                    %s
                    """.formatted(
                    questionText,
                    options,
                    userAnswer,
                    correctAnswer,
                    reason,
                    analysis
            );

            return callAi(prompt);

        } catch (Exception e) {
            e.printStackTrace();
            return "AI 错因分析失败：" + e.getMessage();
        }
    }

    /**
     * AI 学习报告建议
     */
    @Override
    public String generateStudySuggestion(Map<String, Integer> subjectStats, Integer totalWrong) {
        if (totalWrong == null || totalWrong == 0) {
            return "目前没有错题记录，继续保持。";
        }

        StringBuilder prompt = new StringBuilder();

        prompt.append("你是一名专业 AI 学习规划老师，请根据用户错题统计生成学习建议。\n\n");
        prompt.append("用户总共有 ").append(totalWrong).append(" 道错题。\n");
        prompt.append("各科错题统计如下：\n");

        for (Map.Entry<String, Integer> entry : subjectStats.entrySet()) {
            prompt.append("- ")
                    .append(entry.getKey())
                    .append("：")
                    .append(entry.getValue())
                    .append(" 道\n");
        }

        prompt.append("""
                
                请给出中文学习建议。
                要求：
                1. 指出最薄弱的科目
                2. 给出复习优先级
                3. 给出具体学习方法
                4. 不要超过 300 字
                """);

        return callAi(prompt.toString());
    }

    /**
     * AI 老师聊天
     */
    @Override
    public AiChatVO chat(AiChatDTO dto) {
        try {
            Long userId = UserContext.getUserId();

            if (userId == null) {
                throw new RuntimeException("用户未登录");
            }

            StringBuilder prompt = new StringBuilder();

            prompt.append("你是一名耐心、专业的 AI 老师，请用通俗易懂的方式回答学生的问题。\n\n");

            if (dto.getQuestionId() != null) {
                Question question = questionMapper.getById(dto.getQuestionId());

                if (question != null) {
                    prompt.append("下面是学生正在学习的一道题：\n");
                    prompt.append("题目：").append(question.getQuestionText()).append("\n");
                    prompt.append("选项：").append(question.getOptions()).append("\n");
                    prompt.append("正确答案：").append(question.getAnswer()).append("\n");
                    prompt.append("解析：").append(question.getAnalysis()).append("\n\n");
                }
            }

            prompt.append("学生的问题：\n");
            prompt.append(dto.getMessage()).append("\n\n");

            prompt.append("""
                    回答要求：
                    1. 用中文回答
                    2. 尽量讲简单
                    3. 如果涉及题目，请结合题目讲解
                    4. 可以举一个小例子
                    5. 不要超过 500 字
                    """);

            String reply = callAi(prompt.toString());

            AiChat aiChat = new AiChat();
            aiChat.setUserId(userId);
            aiChat.setQuestionId(dto.getQuestionId());
            aiChat.setUserMessage(dto.getMessage());
            aiChat.setAiReply(reply);

            aiChatMapper.insert(aiChat);

            AiChatVO vo = new AiChatVO();
            vo.setChatId(aiChat.getId());
            vo.setReply(reply);

            return vo;

        } catch (Exception e) {
            e.printStackTrace();

            AiChatVO vo = new AiChatVO();
            vo.setReply("AI 老师回复失败：" + e.getMessage());

            return vo;
        }
    }

    /**
     * 查询 AI 聊天历史
     */
    @Override
    public List<AiChat> listChatByUserId(Long userId) {
        return aiChatMapper.listByUserId(userId);
    }

    /**
     * 调用 AI，返回 assistant 的 content
     */
    private String callAi(String prompt) {
        try {
            String responseBody = callAiRaw(prompt);

            JsonNode root = objectMapper.readTree(responseBody);

            return root
                    .path("choices")
                    .get(0)
                    .path("message")
                    .path("content")
                    .asText();

        } catch (Exception e) {
            e.printStackTrace();
            return "AI 调用失败：" + e.getMessage();
        }
    }

    /**
     * 调用 DeepSeek 原始接口，返回完整 JSON
     */
    private String callAiRaw(String prompt) throws Exception {
        RestTemplate restTemplate = new RestTemplate();

        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);
        headers.setBearerAuth(aiConfig.getApiKey());

        Map<String, Object> message = new HashMap<>();
        message.put("role", "user");
        message.put("content", prompt);

        Map<String, Object> body = new HashMap<>();
        body.put("model", aiConfig.getModel());
        body.put("messages", Collections.singletonList(message));

        String bodyJson = objectMapper.writeValueAsString(body);

        HttpEntity<String> request = new HttpEntity<>(bodyJson, headers);

        ResponseEntity<String> response = restTemplate.postForEntity(
                aiConfig.getBaseUrl() + "/v1/chat/completions",
                request,
                String.class
        );

        return response.getBody();
    }
}