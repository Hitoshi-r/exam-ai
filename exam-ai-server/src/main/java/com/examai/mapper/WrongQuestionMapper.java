package com.examai.mapper;

import com.examai.entity.WrongQuestion;
import com.examai.vo.WrongQuestionDetailVO;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;
import java.util.Map;

@Mapper
public interface WrongQuestionMapper {

    void insert(WrongQuestion wrongQuestion);

    List<WrongQuestion> listByUserId(@Param("userId") Long userId);

    int deleteByIdAndUserId(@Param("id") Long id, @Param("userId") Long userId);

    List<WrongQuestionDetailVO> listDetailByUserId(@Param("userId") Long userId);

    WrongQuestionDetailVO getDetailByIdAndUserId(@Param("id") Long id, @Param("userId") Long userId);

    int updateRecommendationByUserId(@Param("wrongQuestion") WrongQuestion wrongQuestion,
                                     @Param("userId") Long userId);

    WrongQuestion getById(@Param("id") Long id);

    WrongQuestion getByUserIdAndQuestionId(@Param("userId") Long userId,
                                           @Param("questionId") Long questionId);

    void update(WrongQuestion wrongQuestion);

    List<Map<String, Object>> countWrongBySubject(@Param("userId") Long userId);
}
