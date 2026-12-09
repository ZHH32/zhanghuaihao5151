package com.campusmeal.service;

import com.campusmeal.model.dto.LoginDTO;
import com.campusmeal.model.dto.RegisterDTO;
import com.campusmeal.model.vo.LoginVO;
import com.campusmeal.model.vo.RegisterVO;

/** 认证业务：注册、登录 */
public interface AuthService {

    RegisterVO register(RegisterDTO dto);

    LoginVO login(LoginDTO dto);
}
