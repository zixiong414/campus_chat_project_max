package org.example.campus_chat_project.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import lombok.RequiredArgsConstructor;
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

    @Override
    public LoginVO login(LoginDTO loginDTO) {
        LambdaQueryWrapper<SysUser> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(SysUser::getUsername, loginDTO.getUsername());
        SysUser sysUser = sysUserMapper.selectOne(wrapper);

        // 校验用户和明文密码
        if (sysUser == null || !sysUser.getPassword().equals(loginDTO.getPassword())) {
            throw new RuntimeException("用户名或密码错误");
        }

        LoginVO vo = new LoginVO();
        vo.setUserId(sysUser.getId());
        vo.setUsername(sysUser.getUsername());
        vo.setNickname(sysUser.getNickname());
        vo.setRole(sysUser.getRole());
        return vo;
    }

    @Override
    public void register(RegisterDTO registerDTO) {
        LambdaQueryWrapper<SysUser> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(SysUser::getUsername, registerDTO.getUsername());
        SysUser existUser = sysUserMapper.selectOne(wrapper);
        if (existUser != null) {
            throw new RuntimeException("该用户名已被注册");
        }

        SysUser user = new SysUser();
        user.setUsername(registerDTO.getUsername());
        // 需求：密码明文存储，不加密
        user.setPassword(registerDTO.getPassword());
        user.setNickname(registerDTO.getNickname());
        user.setRole("USER");
        sysUserMapper.insert(user);
    }
}
