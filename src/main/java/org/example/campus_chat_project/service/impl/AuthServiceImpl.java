package org.example.campus_chat_project.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import lombok.RequiredArgsConstructor;
import org.example.campus_chat_project.common.BusinessException;
import org.example.campus_chat_project.common.Constants;
import org.example.campus_chat_project.common.ResultCode;
import org.example.campus_chat_project.common.TokenManager;
import org.example.campus_chat_project.dto.LoginDTO;
import org.example.campus_chat_project.dto.RegisterDTO;
import org.example.campus_chat_project.entity.SysUser;
import org.example.campus_chat_project.mapper.SysUserMapper;
import org.example.campus_chat_project.service.AuthService;
import org.example.campus_chat_project.vo.LoginVO;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class AuthServiceImpl implements AuthService {

    private final SysUserMapper sysUserMapper;
    private final TokenManager tokenManager;

    @Override
    public LoginVO login(LoginDTO loginDTO) {
        LambdaQueryWrapper<SysUser> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(SysUser::getUsername, loginDTO.getUsername());
        SysUser sysUser = sysUserMapper.selectOne(wrapper);

        // 校验用户和明文密码
        if (sysUser == null || !sysUser.getPassword().equals(loginDTO.getPassword())) {
            throw new BusinessException(ResultCode.LOGIN_FAILED);
        }

        LoginVO vo = new LoginVO();
        vo.setUserId(sysUser.getId());
        vo.setUsername(sysUser.getUsername());
        vo.setNickname(sysUser.getNickname());
        vo.setRole(sysUser.getRole());

        // 生成 token
        String token = tokenManager.createToken(sysUser.getId(), sysUser.getUsername(), sysUser.getRole());
        vo.setToken(token);
        return vo;
    }

    @Override
    public void register(RegisterDTO registerDTO) {
        LambdaQueryWrapper<SysUser> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(SysUser::getUsername, registerDTO.getUsername());
        SysUser existUser = sysUserMapper.selectOne(wrapper);
        if (existUser != null) {
            throw new BusinessException(ResultCode.USERNAME_EXISTS);
        }

        SysUser user = new SysUser();
        user.setUsername(registerDTO.getUsername());
        // 需求：密码明文存储，不加密
        user.setPassword(registerDTO.getPassword());
        user.setNickname(registerDTO.getNickname());
        user.setRole(Constants.ROLE_USER);
        sysUserMapper.insert(user);
    }
}