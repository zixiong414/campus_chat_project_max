package org.example.campus_chat_project.controller;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.example.campus_chat_project.dto.LoginDTO;
import org.example.campus_chat_project.dto.RegisterDTO;
import org.example.campus_chat_project.service.AuthService;
import org.example.campus_chat_project.vo.LoginVO;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import org.example.campus_chat_project.common.Result;

/**
 * 认证控制器：登录、注册
 */
@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
public class AuthController {

    private final AuthService authService;

    /**
     * 用户登录
     */
    @PostMapping("/login")
    public LoginVO login(@Valid @RequestBody LoginDTO loginDTO) {
        return authService.login(loginDTO);
    }

    /**
     * 用户注册
     */
    @PostMapping("/register")
    public Result<?> register(@RequestBody RegisterDTO dto) {
        authService.register(dto);
        return Result.success("注册成功");
    }

}
