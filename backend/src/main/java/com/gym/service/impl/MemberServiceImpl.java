package com.gym.service.impl;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.bean.copier.CopyOptions;
import cn.hutool.core.util.StrUtil;
import cn.hutool.crypto.digest.BCrypt;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.gym.common.BizException;
import com.gym.common.PageVO;
import com.gym.common.ResultCode;
import com.gym.dto.member.*;
import com.gym.entity.Member;
import com.gym.mapper.MemberMapper;
import com.gym.security.UserContext;
import com.gym.service.MemberService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class MemberServiceImpl implements MemberService {

    private static final String DEFAULT_RESET_PASSWORD = "gym123456";
    private static final String ROLE_MEMBER = "MEMBER";

    private final MemberMapper memberMapper;

    @Override
    public PageVO<Member> page(MemberQuery q) {
        Page<Member> page = new Page<>(Math.max(q.getPage(), 1), Math.min(Math.max(q.getSize(), 1), 200));
        LambdaQueryWrapper<Member> w = new LambdaQueryWrapper<>();
        if (StrUtil.isNotBlank(q.getKeyword())) {
            String kw = q.getKeyword().trim();
            w.and(x -> x.like(Member::getUsername, kw)
                    .or().like(Member::getRealName, kw)
                    .or().like(Member::getPhone, kw));
        }
        if (q.getStatus() != null) w.eq(Member::getStatus, q.getStatus());
        if (StrUtil.isNotBlank(q.getMembership())) w.eq(Member::getMembership, q.getMembership());
        w.orderByDesc(Member::getId);
        memberMapper.selectPage(page, w);
        return PageVO.of(page);
    }

    @Override
    public Member detail(Long id) {
        Member m = memberMapper.selectById(id);
        if (m == null) throw new BizException(ResultCode.NOT_FOUND, "会员不存在");
        return m;
    }

    @Override
    @Transactional
    public Member createByAdmin(MemberCreateRequest req) {
        Long exists = memberMapper.selectCount(new LambdaQueryWrapper<Member>()
                .eq(Member::getUsername, req.getUsername()));
        if (exists != null && exists > 0) throw new BizException(ResultCode.USERNAME_EXISTS);

        Member m = BeanUtil.copyProperties(req, Member.class, "password");
        m.setPassword(BCrypt.hashpw(req.getPassword()));
        m.setStatus(1);
        memberMapper.insert(m);
        return m;
    }

    @Override
    @Transactional
    public Member updateByAdmin(Long id, MemberUpdateRequest req) {
        Member m = detail(id);
        BeanUtil.copyProperties(req, m, CopyOptions.create().setIgnoreNullValue(true));
        memberMapper.updateById(m);
        return m;
    }

    @Override
    public void changeStatus(Long id, Integer status) {
        Member m = detail(id);
        m.setStatus(status);
        memberMapper.updateById(m);
    }

    @Override
    public String resetPassword(Long id, String newPassword) {
        Member m = detail(id);
        String pwd = StrUtil.isBlank(newPassword) ? DEFAULT_RESET_PASSWORD : newPassword;
        m.setPassword(BCrypt.hashpw(pwd));
        memberMapper.updateById(m);
        return pwd;
    }

    @Override
    public void delete(Long id) {
        if (memberMapper.deleteById(id) == 0) {
            throw new BizException(ResultCode.NOT_FOUND, "会员不存在");
        }
    }

    @Override
    public Member myProfile() {
        UserContext.CurrentUser u = currentMember();
        return detail(u.getUserId());
    }

    @Override
    @Transactional
    public Member updateMyProfile(MemberProfileUpdateRequest req) {
        Member m = myProfile();
        BeanUtil.copyProperties(req, m, CopyOptions.create().setIgnoreNullValue(true));
        memberMapper.updateById(m);
        return m;
    }

    @Override
    @Transactional
    public void changeMyPassword(MemberPasswordChangeRequest req) {
        Member m = myProfile();
        if (!BCrypt.checkpw(req.getOldPassword(), m.getPassword())) {
            throw new BizException(ResultCode.BAD_REQUEST, "原密码错误");
        }
        m.setPassword(BCrypt.hashpw(req.getNewPassword()));
        memberMapper.updateById(m);
    }

    private UserContext.CurrentUser currentMember() {
        UserContext.CurrentUser u = UserContext.get();
        if (u == null) throw new BizException(ResultCode.UNAUTHORIZED);
        if (!ROLE_MEMBER.equals(u.getRole())) {
            throw new BizException(ResultCode.FORBIDDEN, "仅会员可操作");
        }
        return u;
    }
}
