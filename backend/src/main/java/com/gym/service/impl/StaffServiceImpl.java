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
import com.gym.dto.staff.StaffCreateRequest;
import com.gym.dto.staff.StaffQuery;
import com.gym.dto.staff.StaffUpdateRequest;
import com.gym.entity.SysUser;
import com.gym.mapper.SysUserMapper;
import com.gym.security.RoleGuard;
import com.gym.security.UserContext;
import com.gym.service.StaffService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class StaffServiceImpl implements StaffService {

    private static final String DEFAULT_RESET_PASSWORD = "gym123456";

    private final SysUserMapper sysUserMapper;

    @Override
    public PageVO<SysUser> page(StaffQuery q) {
        Page<SysUser> page = new Page<>(Math.max(q.getPage(), 1), Math.min(Math.max(q.getSize(), 1), 200));
        LambdaQueryWrapper<SysUser> w = new LambdaQueryWrapper<>();
        if (StrUtil.isNotBlank(q.getKeyword())) {
            String kw = q.getKeyword().trim();
            w.and(x -> x.like(SysUser::getUsername, kw)
                    .or().like(SysUser::getRealName, kw)
                    .or().like(SysUser::getPhone, kw));
        }
        if (StrUtil.isNotBlank(q.getRole())) w.eq(SysUser::getRole, q.getRole());
        if (q.getStatus() != null) w.eq(SysUser::getStatus, q.getStatus());
        w.orderByDesc(SysUser::getId);
        sysUserMapper.selectPage(page, w);
        return PageVO.of(page);
    }

    @Override
    public SysUser detail(Long id) {
        SysUser u = sysUserMapper.selectById(id);
        if (u == null) throw new BizException(ResultCode.NOT_FOUND, "员工不存在");
        return u;
    }

    @Override
    @Transactional
    public SysUser create(StaffCreateRequest req) {
        Long exists = sysUserMapper.selectCount(new LambdaQueryWrapper<SysUser>()
                .eq(SysUser::getUsername, req.getUsername()));
        if (exists != null && exists > 0) throw new BizException(ResultCode.USERNAME_EXISTS);

        SysUser u = new SysUser();
        u.setUsername(req.getUsername());
        u.setPassword(BCrypt.hashpw(req.getPassword()));
        u.setRealName(req.getRealName());
        u.setRole(req.getRole());
        u.setPhone(req.getPhone());
        u.setStatus(1);
        sysUserMapper.insert(u);
        return u;
    }

    @Override
    @Transactional
    public SysUser update(Long id, StaffUpdateRequest req) {
        SysUser u = detail(id);
        // 防御：将仅有的 ADMIN 改为 STAFF 会丢权限
        if ("ADMIN".equals(u.getRole()) && "STAFF".equals(req.getRole())) {
            ensureNotLastAdmin(id);
        }
        BeanUtil.copyProperties(req, u, CopyOptions.create().setIgnoreNullValue(true).ignoreCase());
        sysUserMapper.updateById(u);
        return u;
    }

    @Override
    public void changeStatus(Long id, Integer status) {
        SysUser u = detail(id);
        if ("ADMIN".equals(u.getRole()) && status != null && status == 0) {
            ensureNotLastAdmin(id);
        }
        u.setStatus(status);
        sysUserMapper.updateById(u);
    }

    @Override
    public String resetPassword(Long id, String newPassword) {
        SysUser u = detail(id);
        String pwd = StrUtil.isBlank(newPassword) ? DEFAULT_RESET_PASSWORD : newPassword;
        u.setPassword(BCrypt.hashpw(pwd));
        sysUserMapper.updateById(u);
        return pwd;
    }

    @Override
    @Transactional
    public void delete(Long id) {
        SysUser u = detail(id);
        UserContext.CurrentUser current = UserContext.get();
        if (current != null && id.equals(current.getUserId())) {
            throw new BizException(ResultCode.BAD_REQUEST, "不能删除自己");
        }
        if ("ADMIN".equals(u.getRole())) ensureNotLastAdmin(id);
        sysUserMapper.deleteById(id);
    }

    private void ensureNotLastAdmin(Long excludeId) {
        Long count = sysUserMapper.selectCount(new LambdaQueryWrapper<SysUser>()
                .eq(SysUser::getRole, RoleGuard.ADMIN)
                .eq(SysUser::getStatus, 1)
                .ne(SysUser::getId, excludeId));
        if (count == null || count == 0) {
            throw new BizException(ResultCode.BAD_REQUEST, "不能移除最后一个启用中的管理员");
        }
    }
}
