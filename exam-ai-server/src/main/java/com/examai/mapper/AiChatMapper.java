package com.examai.mapper;

import com.examai.entity.AiChat;
import org.apache.ibatis.annotations.Mapper;

import java.util.List;

@Mapper
public interface AiChatMapper {

    void insert(AiChat aiChat);

    List<AiChat> listByUserId(Long userId);
}