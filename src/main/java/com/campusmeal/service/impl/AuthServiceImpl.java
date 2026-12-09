package com.campusmeal.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.campusmeal.common.LoginUser;
import com.campusmeal.exception.BusinessException;
import com.campusmeal.mapper.UserMapper;
import com.campusmeal.model.User;
import com.campusmeal.model.dto.LoginDTO;
import com.campusmeal.model.dto.RegisterDTO;
import com.campusmeal.model.vo.LoginVO;
import com.campusmeal.model.vo.RegisterVO;
import com.campusmeal.service.AuthService;
import com.campusmeal.util.JwtUtil;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.util.DigestUtils;

import java.nio.charset.StandardCharsets;
import java.time.LocalDateTime;

/** 认证业务：注册、登录。密码只出现在请求体里，日志一律不记录 */
@Slf4j
@Service
public class AuthServiceImpl implements AuthService {

    @Autowired
    private UserMapper userMapper;

    @Autowired
    private JwtUtil jwtUtil;

    @Override
    public RegisterVO register(RegisterDTO dto) {
        if (!dto.getPassword().equals(dto.getConfirmPassword())) {
            throw new BusinessException(400, "两次输入的密码不一致");
        }
        Long count = userMapper.selectCount(new LambdaQueryWrapper<User>()
                .eq(User::getUsername, dto.getUsername()));
        if (count > 0) {
            throw new BusinessException(409, "用户名已存在");
        }

        User user = new User();
        user.setUsername(dto.getUsername());
        user.setPassword(md5(dto.getPassword()));
        // 注册只能创建顾客，商家账号由数据库种子数据提供
        user.setRole("USER");
        user.setNickname(dto.getNickname());
        user.setCreateTime(LocalDateTime.now());
        userMapper.insert(user);

        log.info("用户注册成功：userId={}, username={}, role={}",
                user.getId(), user.getUsername(), user.getRole());
        return new RegisterVO(user.getId(), user.getUsername(), user.getNickname(), user.getRole());
    }

    @Override
    public LoginVO login(LoginDTO dto) {
        User user = userMapper.selectOne(new LambdaQueryWrapper<User>()
                .eq(User::getUsername, dto.getUsername()));
        if (user == null || !user.getPassword().equals(md5(dto.getPassword()))) {
            log.info("登录失败：用户名或密码错误，username={}", dto.getUsername());
            throw new BusinessException(400, "用户名或密码错误");
        }
        LoginUser loginUser = new LoginUser(user.getId(), user.getUsername(), user.getRole());
        String token = jwtUtil.generateToken(loginUser);
        log.info("用户登录成功：userId={}, username={}, role={}",
                user.getId(), user.getUsername(), user.getRole());
        return new LoginVO(token, user.getId(), user.getUsername(), user.getNickname(), user.getRole());
    }

    /** 密码摘要存储，不存明文 */
    private String md5(String raw) {
        return DigestUtils.md5DigestAsHex(raw.getBytes(StandardCharsets.UTF_8));
    }
}
