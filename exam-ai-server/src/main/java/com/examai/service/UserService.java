package com.examai.service;

import com.examai.dto.UserLoginDTO;
import com.examai.dto.UserRegisterDTO;

public interface UserService {

    void register(UserRegisterDTO dto);

    String login(UserLoginDTO dto);
}