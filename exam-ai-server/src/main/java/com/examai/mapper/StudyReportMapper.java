package com.examai.mapper;

import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;
import java.util.Map;

@Mapper
public interface StudyReportMapper {

    Integer countWrongByUserId(@Param("userId") Long userId);

    List<Map<String,Object>> countWrongBySubject(@Param("userId") Long userId);

    List<Map<String,Object>> countWrongByDate(@Param("userId") Long userId);
}