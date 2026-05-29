package com.examai.mapper;

import com.examai.entity.Question;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

@Mapper
public interface QuestionMapper {

    void insert(Question question);

    List<Question> list();

    List<Question> search(@Param("keyword") String keyword);

    void updateAiResult(Question question);

    void update(Question question);

    void deleteById(@Param("id") Long id);

    Question getById(@Param("id") Long id);

    List<Question> recommendBySubject(@Param("subject") String subject);
}
