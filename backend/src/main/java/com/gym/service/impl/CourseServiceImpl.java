package com.gym.service.impl;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.bean.copier.CopyOptions;
import cn.hutool.core.util.StrUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.gym.common.BizException;
import com.gym.common.PageVO;
import com.gym.common.ResultCode;
import com.gym.dto.course.CourseCreateRequest;
import com.gym.dto.course.CourseQuery;
import com.gym.dto.course.CourseUpdateRequest;
import com.gym.entity.Course;
import com.gym.entity.SysUser;
import com.gym.mapper.CourseMapper;
import com.gym.mapper.SysUserMapper;
import com.gym.service.CourseService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.function.Function;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class CourseServiceImpl implements CourseService {

    private final CourseMapper courseMapper;
    private final SysUserMapper sysUserMapper;

    @Override
    public PageVO<Course> page(CourseQuery q) {
        Page<Course> page = new Page<>(Math.max(q.getPage(), 1), Math.min(Math.max(q.getSize(), 1), 200));
        LambdaQueryWrapper<Course> w = new LambdaQueryWrapper<>();
        if (StrUtil.isNotBlank(q.getName())) w.like(Course::getName, q.getName().trim());
        if (q.getCoachId() != null) w.eq(Course::getCoachId, q.getCoachId());
        if (StrUtil.isNotBlank(q.getStatus())) w.eq(Course::getStatus, q.getStatus());
        if (q.getStartFrom() != null) w.ge(Course::getStartTime, q.getStartFrom());
        if (q.getStartTo() != null) w.lt(Course::getStartTime, q.getStartTo());
        w.orderByAsc(Course::getStartTime);
        courseMapper.selectPage(page, w);
        fillCoachNames(page.getRecords());
        return PageVO.of(page);
    }

    @Override
    public Course detail(Long id) {
        Course c = courseMapper.selectById(id);
        if (c == null) throw new BizException(ResultCode.NOT_FOUND, "课程不存在");
        fillCoachNames(List.of(c));
        return c;
    }

    @Override
    @Transactional
    public Course create(CourseCreateRequest req) {
        validateTime(req.getStartTime(), req.getEndTime());
        Course c = BeanUtil.copyProperties(req, Course.class);
        c.setEnrolled(0);
        c.setStatus("OPEN");
        courseMapper.insert(c);
        return detail(c.getId());
    }

    @Override
    @Transactional
    public Course update(Long id, CourseUpdateRequest req) {
        Course c = courseMapper.selectById(id);
        if (c == null) throw new BizException(ResultCode.NOT_FOUND, "课程不存在");
        BeanUtil.copyProperties(req, c, CopyOptions.create().setIgnoreNullValue(true));
        if (c.getStartTime() != null && c.getEndTime() != null) {
            validateTime(c.getStartTime(), c.getEndTime());
        }
        if (c.getCapacity() != null && c.getEnrolled() != null && c.getCapacity() < c.getEnrolled()) {
            throw new BizException(ResultCode.BAD_REQUEST, "新容量不能小于已报名人数 " + c.getEnrolled());
        }
        courseMapper.updateById(c);
        return detail(id);
    }

    @Override
    public void changeStatus(Long id, String status) {
        Course c = courseMapper.selectById(id);
        if (c == null) throw new BizException(ResultCode.NOT_FOUND, "课程不存在");
        c.setStatus(status);
        courseMapper.updateById(c);
    }

    @Override
    public void delete(Long id) {
        if (courseMapper.deleteById(id) == 0) {
            throw new BizException(ResultCode.NOT_FOUND, "课程不存在");
        }
    }

    private void validateTime(java.time.LocalDateTime start, java.time.LocalDateTime end) {
        if (start == null || end == null || !end.isAfter(start)) {
            throw new BizException(ResultCode.BAD_REQUEST, "结束时间必须晚于开始时间");
        }
    }

    private void fillCoachNames(List<Course> list) {
        if (list == null || list.isEmpty()) return;
        Set<Long> ids = list.stream().map(Course::getCoachId).filter(java.util.Objects::nonNull).collect(Collectors.toSet());
        if (ids.isEmpty()) return;
        Map<Long, String> map = sysUserMapper.selectBatchIds(ids).stream()
                .collect(Collectors.toMap(SysUser::getId, u -> StrUtil.blankToDefault(u.getRealName(), u.getUsername()), (a, b) -> a));
        list.forEach(c -> {
            if (c.getCoachId() != null) c.setCoachName(map.get(c.getCoachId()));
        });
    }
}
