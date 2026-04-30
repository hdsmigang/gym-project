package com.gym.service.impl;

import cn.hutool.core.util.StrUtil;
import cn.hutool.core.date.DateUtil;
import cn.hutool.core.util.RandomUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.gym.common.BizException;
import com.gym.common.PageVO;
import com.gym.common.ResultCode;
import com.gym.dto.order.OrderEnrollRequest;
import com.gym.dto.order.OrderQuery;
import com.gym.entity.Course;
import com.gym.entity.CourseOrder;
import com.gym.entity.Member;
import com.gym.mapper.CourseMapper;
import com.gym.mapper.CourseOrderMapper;
import com.gym.mapper.MemberMapper;
import com.gym.security.RoleGuard;
import com.gym.security.UserContext;
import com.gym.service.CourseOrderService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class CourseOrderServiceImpl implements CourseOrderService {

    private final CourseOrderMapper orderMapper;
    private final CourseMapper courseMapper;
    private final MemberMapper memberMapper;

    @Override
    @Transactional
    public CourseOrder enroll(OrderEnrollRequest req) {
        UserContext.CurrentUser u = RoleGuard.requireMember();

        Course c = courseMapper.selectById(req.getCourseId());
        if (c == null) throw new BizException(ResultCode.NOT_FOUND, "课程不存在");
        if (!"OPEN".equals(c.getStatus())) throw new BizException(ResultCode.BAD_REQUEST, "课程未开放报名");
        if (c.getStartTime() != null && c.getStartTime().isBefore(LocalDateTime.now())) {
            throw new BizException(ResultCode.BAD_REQUEST, "课程已开始，无法报名");
        }

        Long existing = orderMapper.selectCount(new LambdaQueryWrapper<CourseOrder>()
                .eq(CourseOrder::getMemberId, u.getUserId())
                .eq(CourseOrder::getCourseId, req.getCourseId())
                .eq(CourseOrder::getStatus, "PAID"));
        if (existing != null && existing > 0) {
            throw new BizException(ResultCode.CONFLICT, "已报名该课程");
        }

        int seat = courseMapper.tryReserveSeat(req.getCourseId());
        if (seat == 0) throw new BizException(ResultCode.CONFLICT, "课程已满或已关闭");

        CourseOrder order = new CourseOrder();
        order.setOrderNo(genOrderNo());
        order.setMemberId(u.getUserId());
        order.setCourseId(c.getId());
        order.setAmount(c.getPrice());
        order.setStatus("PAID");
        order.setPayTime(LocalDateTime.now());
        orderMapper.insert(order);

        enrich(List.of(order));
        return order;
    }

    @Override
    @Transactional
    public void cancelByMember(Long orderId) {
        UserContext.CurrentUser u = RoleGuard.requireMember();
        CourseOrder o = orderMapper.selectById(orderId);
        if (o == null) throw new BizException(ResultCode.NOT_FOUND, "订单不存在");
        if (!o.getMemberId().equals(u.getUserId())) throw new BizException(ResultCode.FORBIDDEN);
        if (!"PAID".equals(o.getStatus())) throw new BizException(ResultCode.BAD_REQUEST, "订单不可取消");

        Course c = courseMapper.selectById(o.getCourseId());
        if (c != null && c.getStartTime() != null && c.getStartTime().isBefore(LocalDateTime.now())) {
            throw new BizException(ResultCode.BAD_REQUEST, "课程已开始，无法取消");
        }

        o.setStatus("CANCELLED");
        orderMapper.updateById(o);
        courseMapper.releaseSeat(o.getCourseId());
    }

    @Override
    public PageVO<CourseOrder> myOrders(OrderQuery q) {
        UserContext.CurrentUser u = RoleGuard.requireMember();
        Page<CourseOrder> page = new Page<>(Math.max(q.getPage(), 1), Math.min(Math.max(q.getSize(), 1), 200));
        LambdaQueryWrapper<CourseOrder> w = new LambdaQueryWrapper<CourseOrder>()
                .eq(CourseOrder::getMemberId, u.getUserId())
                .orderByDesc(CourseOrder::getId);
        if (StrUtil.isNotBlank(q.getStatus())) w.eq(CourseOrder::getStatus, q.getStatus());
        if (q.getCourseId() != null) w.eq(CourseOrder::getCourseId, q.getCourseId());
        orderMapper.selectPage(page, w);
        enrich(page.getRecords());
        return PageVO.of(page);
    }

    @Override
    public PageVO<CourseOrder> adminPage(OrderQuery q) {
        Page<CourseOrder> page = new Page<>(Math.max(q.getPage(), 1), Math.min(Math.max(q.getSize(), 1), 200));
        LambdaQueryWrapper<CourseOrder> w = new LambdaQueryWrapper<CourseOrder>()
                .orderByDesc(CourseOrder::getId);
        if (StrUtil.isNotBlank(q.getStatus())) w.eq(CourseOrder::getStatus, q.getStatus());
        if (q.getMemberId() != null) w.eq(CourseOrder::getMemberId, q.getMemberId());
        if (q.getCourseId() != null) w.eq(CourseOrder::getCourseId, q.getCourseId());
        if (StrUtil.isNotBlank(q.getOrderNo())) w.eq(CourseOrder::getOrderNo, q.getOrderNo().trim());
        orderMapper.selectPage(page, w);
        enrich(page.getRecords());
        return PageVO.of(page);
    }

    @Override
    public CourseOrder detail(Long orderId) {
        CourseOrder o = orderMapper.selectById(orderId);
        if (o == null) throw new BizException(ResultCode.NOT_FOUND, "订单不存在");
        UserContext.CurrentUser u = UserContext.get();
        if (u != null && RoleGuard.MEMBER.equals(u.getRole()) && !u.getUserId().equals(o.getMemberId())) {
            throw new BizException(ResultCode.FORBIDDEN);
        }
        enrich(List.of(o));
        return o;
    }

    @Override
    @Transactional
    public void refund(Long orderId) {
        CourseOrder o = orderMapper.selectById(orderId);
        if (o == null) throw new BizException(ResultCode.NOT_FOUND, "订单不存在");
        if (!"PAID".equals(o.getStatus())) throw new BizException(ResultCode.BAD_REQUEST, "仅 PAID 订单可退款");
        o.setStatus("REFUNDED");
        orderMapper.updateById(o);
        courseMapper.releaseSeat(o.getCourseId());
    }

    /** orderNo: yyyyMMddHHmmss + 6位随机数字 */
    private String genOrderNo() {
        return DateUtil.format(new java.util.Date(), "yyyyMMddHHmmss") + RandomUtil.randomNumbers(6);
    }

    private void enrich(List<CourseOrder> list) {
        if (list == null || list.isEmpty()) return;
        Set<Long> memberIds = list.stream().map(CourseOrder::getMemberId).filter(Objects::nonNull).collect(Collectors.toSet());
        Set<Long> courseIds = list.stream().map(CourseOrder::getCourseId).filter(Objects::nonNull).collect(Collectors.toSet());

        Map<Long, Member> memberMap = memberIds.isEmpty() ? Map.of()
                : memberMapper.selectBatchIds(memberIds).stream().collect(Collectors.toMap(Member::getId, m -> m, (a, b) -> a));
        Map<Long, Course> courseMap = courseIds.isEmpty() ? Map.of()
                : courseMapper.selectBatchIds(courseIds).stream().collect(Collectors.toMap(Course::getId, c -> c, (a, b) -> a));

        list.forEach(o -> {
            Member m = memberMap.get(o.getMemberId());
            if (m != null) o.setMemberName(StrUtil.blankToDefault(m.getRealName(), m.getUsername()));
            Course c = courseMap.get(o.getCourseId());
            if (c != null) {
                o.setCourseName(c.getName());
                o.setCourseStartTime(c.getStartTime());
            }
        });
    }
}
