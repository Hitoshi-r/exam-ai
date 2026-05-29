package com.examai.service.impl;

import com.examai.dto.UserLoginDTO;
import com.examai.dto.UserRegisterDTO;
import com.examai.entity.User;
import com.examai.mapper.UserMapper;
import com.examai.service.UserService;
import com.examai.utils.JwtUtils;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

@Service
@RequiredArgsConstructor
public class UserServiceImpl implements UserService {

    private final UserMapper userMapper;
    private final PasswordEncoder passwordEncoder;

    @Override
    public void register(UserRegisterDTO dto) {
        String username = dto == null ? null : dto.getUsername();
        String password = dto == null ? null : dto.getPassword();

        if (!StringUtils.hasText(username)) {
            throw new RuntimeException("用户名不能为空");
        }
        if (!StringUtils.hasText(password)) {
            throw new RuntimeException("密码不能为空");
        }
        if (password.length() < 6) {
            throw new RuntimeException("密码长度不能少于6位");
        }

        User oldUser = userMapper.findByUsername(username.trim());
        if (oldUser != null) {
            throw new RuntimeException("用户名已存在");
        }

        User user = new User();
        user.setUsername(username.trim());
        user.setPassword(passwordEncoder.encode(password));
        user.setNickname(StringUtils.hasText(dto.getNickname()) ? dto.getNickname().trim() : username.trim());
        userMapper.insert(user);
    }

    @Override
    public String login(UserLoginDTO dto) {
        String username = dto == null ? null : dto.getUsername();
        String password = dto == null ? null : dto.getPassword();

        if (!StringUtils.hasText(username) || !StringUtils.hasText(password)) {
            throw new RuntimeException("用户名或密码不能为空");
        }

        User user = userMapper.findByUsername(username.trim());
        if (user == null) {
            throw new RuntimeException("用户不存在");
        }

        String dbPassword = user.getPassword();
        boolean matched;

        if (dbPassword != null && dbPassword.startsWith("$2")) {
            matched = passwordEncoder.matches(password, dbPassword);
        } else {
            matched = password.equals(dbPassword);
            if (matched) {
                userMapper.updatePassword(user.getId(), passwordEncoder.encode(password));
            }
        }

        if (!matched) {
            throw new RuntimeException("密码错误");
        }

        return JwtUtils.generateToken(user.getId(), user.getUsername());
    }
}
