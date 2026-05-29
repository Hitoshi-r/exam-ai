package com.examai.service.impl;

import com.examai.dto.PracticeRecordDTO;
import com.examai.entity.PracticeRecord;
import com.examai.entity.Question;
import com.examai.mapper.PracticeRecordMapper;
import com.examai.mapper.QuestionMapper;
import com.examai.mapper.WrongQuestionMapper;
import com.examai.entity.WrongQuestion;
import com.examai.service.PracticeService;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.Map;
import com.examai.vo.PracticeHistoryVO;
import java.util.List;

import com.examai.vo.PracticeStatsVO;
import com.examai.utils.UserContext;


@Service
public class PracticeServiceImpl implements PracticeService {

    private final QuestionMapper questionMapper;
    private final PracticeRecordMapper recordMapper;
    private final WrongQuestionMapper wrongMapper;

    public PracticeServiceImpl(QuestionMapper questionMapper,
                               PracticeRecordMapper recordMapper,
                               WrongQuestionMapper wrongMapper) {
        this.questionMapper = questionMapper;
        this.recordMapper = recordMapper;
        this.wrongMapper = wrongMapper;
    }

    @Override
    public Map<String, Object> submit(PracticeRecordDTO dto) {

        Long userId = UserContext.getUserId(); // 从 JWT 获取用户ID
        if (userId == null) {
            throw new RuntimeException("用户未登录");
        }
        if (dto.getQuestionId() == null) {
            throw new RuntimeException("题目ID不能为空");
        }
        if (dto.getUserAnswer() == null || dto.getUserAnswer().trim().isEmpty()) {
            throw new RuntimeException("答案不能为空");
        }

        Question question = questionMapper.getById(dto.getQuestionId());
        if (question == null) {
            throw new RuntimeException("题目不存在");
        }

        boolean isCorrect = dto.getUserAnswer().trim().equalsIgnoreCase(question.getAnswer().trim());

        // 保存答题记录
        PracticeRecord record = new PracticeRecord();
        record.setUserId(userId);
        record.setQuestionId(dto.getQuestionId());
        record.setUserAnswer(dto.getUserAnswer());
        record.setCorrect(isCorrect ? 1 : 0);
        record.setDuration(dto.getDuration());
        recordMapper.insert(record);

        // 如果答错，自动加入错题本；同一用户同一道题不会重复插入，而是更新已有错题
        if (!isCorrect) {
            WrongQuestion wq = new WrongQuestion();
            wq.setUserId(userId);
            wq.setQuestionId(dto.getQuestionId());
            wq.setUserAnswer(dto.getUserAnswer());
            wq.setCorrectAnswer(question.getAnswer());
            wq.setReason("练题答错自动加入错题本");

            WrongQuestion exist = wrongMapper.getByUserIdAndQuestionId(userId, dto.getQuestionId());
            if (exist != null) {
                exist.setUserAnswer(wq.getUserAnswer());
                exist.setCorrectAnswer(wq.getCorrectAnswer());
                exist.setReason(wq.getReason());
                exist.setDeleted(0);
                wrongMapper.update(exist);
            } else {
                wrongMapper.insert(wq);
            }
        }

        // 返回结果
        Map<String,Object> result = new HashMap<>();
        result.put("correct", isCorrect);
        result.put("correctAnswer", question.getAnswer());
        result.put("analysis", question.getAnalysis());

        return result;
    }

    @Override
    public List<PracticeHistoryVO> history(Long userId) {
        return recordMapper.historyByUserId(userId);
    }


    @Override
    public PracticeStatsVO stats(Long userId) {

        Map<String, Object> row = recordMapper.statsByUserId(userId);

        Number totalNumber = (Number) row.get("totalCount");
        Number correctNumber = (Number) row.get("correctCount");
        Number wrongNumber = (Number) row.get("wrongCount");
        Number avgNumber = (Number) row.get("averageDuration");

        int totalCount = totalNumber == null ? 0 : totalNumber.intValue();
        int correctCount = correctNumber == null ? 0 : correctNumber.intValue();
        int wrongCount = wrongNumber == null ? 0 : wrongNumber.intValue();

        double averageDuration = avgNumber == null ? 0.0 : avgNumber.doubleValue();

        double accuracyRate = 0.0;
        if (totalCount > 0) {
            accuracyRate = correctCount * 100.0 / totalCount;
        }

        PracticeStatsVO vo = new PracticeStatsVO();
        vo.setUserId(userId);
        vo.setTotalCount(totalCount);
        vo.setCorrectCount(correctCount);
        vo.setWrongCount(wrongCount);
        vo.setAccuracyRate(accuracyRate);
        vo.setAverageDuration(averageDuration);

        return vo;
    }

    @Override
    public List<Question> recommend(Long userId) {

        List<Map<String, Object>> subjectRows = wrongMapper.countWrongBySubject(userId);

        if (subjectRows == null || subjectRows.isEmpty()) {
            return questionMapper.list();
        }

        Map<String, Object> first = subjectRows.get(0);
        String subject = String.valueOf(first.get("subject"));

        List<Question> questions = questionMapper.recommendBySubject(subject);

        if (questions == null || questions.isEmpty()) {
            return questionMapper.list();
        }

        return questions;
    }

}