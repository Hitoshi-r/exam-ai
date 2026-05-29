package com.examai.service;

import com.examai.dto.PracticeRecordDTO;
import com.examai.entity.Question;
import com.examai.vo.PracticeHistoryVO;
import com.examai.vo.PracticeStatsVO;

import java.util.List;
import java.util.Map;

public interface PracticeService {

    /**
     * 用户提交练习题
     * @return 返回判题结果，包含正确答案、解析
     */
    Map<String,Object> submit(PracticeRecordDTO dto);
    List<PracticeHistoryVO> history(Long userId);
    PracticeStatsVO stats(Long userId);
    List<Question> recommend(Long userId);
}