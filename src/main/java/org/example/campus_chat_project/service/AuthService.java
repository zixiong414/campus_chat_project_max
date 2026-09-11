package org.example.campus_chat_project.service;

import org.example.campus_chat_project.dto.LoginDTO;
import org.example.campus_chat_project.dto.RegisterDTO;
import org.example.campus_chat_project.vo.LoginVO;

public interface AuthService {

    /**
     * 登录
     * @param loginDTO 登录参数
     * @return LoginVO
     */
    LoginVO login(LoginDTO loginDTO);

    /**
     * 注册
     * @param registerDTO 注册参数
     */
    void register(RegisterDTO registerDTO);
}
