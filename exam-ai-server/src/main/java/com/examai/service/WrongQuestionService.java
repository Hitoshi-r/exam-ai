package com.examai.service;

import com.examai.entity.WrongQuestion;
import com.examai.vo.WrongQuestionDetailVO;

import java.util.List;

public interface WrongQuestionService {

    /**
     * 新增或更新错题
     * 如果同一用户同一道题已经存在，更新已有记录，否则插入新记录
     */
    void addOrUpdate(WrongQuestion wrongQuestion);

    List<WrongQuestion> listByUserId(Long userId);

    List<WrongQuestionDetailVO> listDetailByUserId(Long userId);

    void deleteById(Long id, Long userId);

    /**
     * 生成 AI 推荐解析
     */
    String generateAiRecommendation(Long id, Long userId);
}
