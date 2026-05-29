package com.examai.mapper;

import com.examai.entity.QuestionCorrection;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

@Mapper
public interface QuestionCorrectionMapper {
    void insert(QuestionCorrection correction);

    List<QuestionCorrection> list();

    QuestionCorrection getById(@Param("id") Long id);

    void updateStatus(@Param("id") Long id, @Param("status") String status);
}
