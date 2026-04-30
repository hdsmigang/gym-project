package com.gym.service.impl;

import cn.hutool.crypto.digest.BCrypt;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.gym.common.BizException;
import com.gym.common.ResultCode;
import com.gym.dto.auth.LoginRequest;
import com.gym.dto.auth.LoginResponse;
import com.gym.dto.auth.RegisterMemberRequest;
import com.gym.entity.Member;
import com.gym.entity.SysUser;
import com.gym.mapper.MemberMapper;
import com.gym.mapper.SysUserMapper;
import com.gym.security.JwtUtil;
import com.gym.service.AuthService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class AuthServiceImpl implements AuthService {

    public static final String ROLE_MEMBER = "MEMBER";

    private final SysUserMapper sysUserMapper;
    private final MemberMapper memberMapper;
    private final JwtUtil jwtUtil;

    @Override
    public LoginResponse adminLogin(LoginRequest req) {
        SysUser u = sysUserMapper.selectOne(new LambdaQueryWrapper<SysUser>()
                .eq(SysUser::getUsername, req.getUsername()));
        if (u == null || !BCrypt.checkpw(req.getPassword(), u.getPassword())) {
            throw new BizException(ResultCode.USERNAME_OR_PASSWORD_ERROR);
        }
        if (u.getStatus() != null && u.getStatus() == 0) {
            throw new BizException(ResultCode.USER_DISABLED);
        }
        String token = jwtUtil.issue(u.getId(), u.getRole(), u.getUsername());
        return LoginResponse.builder()
                .token(token).userId(u.getId()).username(u.getUsername())
                .realName(u.getRealName()).role(u.getRole())
                .build();
    }

    @Override
    public LoginResponse memberLogin(LoginRequest req) {
        Member m = memberMapper.selectOne(new LambdaQueryWrapper<Member>()
                .eq(Member::getUsername, req.getUsername()));
        if (m == null || !BCrypt.checkpw(req.getPassword(), m.getPassword())) {
            throw new BizException(ResultCode.USERNAME_OR_PASSWORD_ERROR);
        }
        if (m.getStatus() != null && m.getStatus() == 0) {
            throw new BizException(ResultCode.USER_DISABLED);
        }
        String token = jwtUtil.issue(m.getId(), ROLE_MEMBER, m.getUsername());
        return LoginResponse.builder()
                .token(token).userId(m.getId()).username(m.getUsername())
                .realName(m.getRealName()).role(ROLE_MEMBER)
                .build();
    }

    @Override
    @Transactional
    public LoginResponse memberRegister(RegisterMemberRequest req) {
        Long exists = memberMapper.selectCount(new LambdaQueryWrapper<Member>()
                .eq(Member::getUsername, req.getUsername()));
        if (exists != null && exists > 0) {
            throw new BizException(ResultCode.USERNAME_EXISTS);
        }
        Member m = new Member();
        m.setUsername(req.getUsername());
        m.setPassword(BCrypt.hashpw(req.getPassword()));
        m.setRealName(req.getRealName());
        m.setPhone(req.getPhone());
        m.setStatus(1);
        memberMapper.insert(m);

        String token = jwtUtil.issue(m.getId(), ROLE_MEMBER, m.getUsername());
        return LoginResponse.builder()
                .token(token).userId(m.getId()).username(m.getUsername())
                .realName(m.getRealName()).role(ROLE_MEMBER)
                .build();
    }
}
