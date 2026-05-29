package com.examai.mapper;

import com.examai.entity.PracticeRecord;
import com.examai.vo.PracticeHistoryVO;
import org.apache.ibatis.annotations.Mapper;

import java.util.List;
import java.util.Map;

@Mapper
public interface PracticeRecordMapper {

    void insert(PracticeRecord record);

    List<PracticeHistoryVO> historyByUserId(Long userId);

    Map<String, Object> statsByUserId(Long userId);
}