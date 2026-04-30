package com.gym.service.impl;

import cn.hutool.core.util.StrUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.gym.common.BizException;
import com.gym.common.PageVO;
import com.gym.common.ResultCode;
import com.gym.config.ReservationProperties;
import com.gym.dto.reservation.AvailabilityVO;
import com.gym.dto.reservation.ReservationCreateRequest;
import com.gym.dto.reservation.ReservationQuery;
import com.gym.entity.Member;
import com.gym.entity.Reservation;
import com.gym.mapper.MemberMapper;
import com.gym.mapper.ReservationMapper;
import com.gym.security.RoleGuard;
import com.gym.security.UserContext;
import com.gym.service.ReservationService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.*;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class ReservationServiceImpl implements ReservationService {

    private final ReservationMapper reservationMapper;
    private final MemberMapper memberMapper;
    private final ReservationProperties props;

    @Override
    public AvailabilityVO availability(LocalDate date) {
        validateDate(date);
        Map<String, Long> bookedMap = reservationMapper.countByDate(date).stream()
                .collect(Collectors.toMap(
                        m -> String.valueOf(m.get("slot")),
                        m -> ((Number) m.get("cnt")).longValue(),
                        (a, b) -> a));
        List<AvailabilityVO.SlotAvailability> slots = props.getSlots().stream()
                .map(s -> {
                    int booked = bookedMap.getOrDefault(s, 0L).intValue();
                    return new AvailabilityVO.SlotAvailability(s, booked, Math.max(0, props.getMaxPerSlot() - booked));
                })
                .collect(Collectors.toList());
        return new AvailabilityVO(date, props.getMaxPerSlot(), slots);
    }

    @Override
    @Transactional
    public Reservation book(ReservationCreateRequest req) {
        UserContext.CurrentUser u = RoleGuard.requireMember();
        validateDate(req.getReserveDate());
        if (!props.getSlots().contains(req.getTimeSlot())) {
            throw new BizException(ResultCode.BAD_REQUEST, "无效时段，请使用列表中的时段");
        }

        // 加锁计数：MySQL FOR UPDATE 在 (reserve_date, time_slot) 范围上加间隙锁
        long booked = reservationMapper.lockAndCount(req.getReserveDate(), req.getTimeSlot());
        if (booked >= props.getMaxPerSlot()) {
            throw new BizException(ResultCode.CONFLICT, "该时段已约满");
        }

        Long mine = reservationMapper.selectCount(new LambdaQueryWrapper<Reservation>()
                .eq(Reservation::getMemberId, u.getUserId())
                .eq(Reservation::getReserveDate, req.getReserveDate())
                .eq(Reservation::getTimeSlot, req.getTimeSlot())
                .eq(Reservation::getStatus, "BOOKED"));
        if (mine != null && mine > 0) {
            throw new BizException(ResultCode.CONFLICT, "已预约该时段");
        }

        Reservation r = new Reservation();
        r.setMemberId(u.getUserId());
        r.setReserveDate(req.getReserveDate());
        r.setTimeSlot(req.getTimeSlot());
        r.setStatus("BOOKED");
        r.setRemark(req.getRemark());
        reservationMapper.insert(r);
        return r;
    }

    @Override
    @Transactional
    public void cancelByMember(Long id) {
        UserContext.CurrentUser u = RoleGuard.requireMember();
        Reservation r = reservationMapper.selectById(id);
        if (r == null) throw new BizException(ResultCode.NOT_FOUND, "预约不存在");
        if (!r.getMemberId().equals(u.getUserId())) throw new BizException(ResultCode.FORBIDDEN);
        if (!"BOOKED".equals(r.getStatus())) throw new BizException(ResultCode.BAD_REQUEST, "当前状态不可取消");
        if (r.getReserveDate().isBefore(LocalDate.now())) {
            throw new BizException(ResultCode.BAD_REQUEST, "过期预约不可取消");
        }
        r.setStatus("CANCELLED");
        reservationMapper.updateById(r);
    }

    @Override
    public PageVO<Reservation> myReservations(ReservationQuery q) {
        UserContext.CurrentUser u = RoleGuard.requireMember();
        Page<Reservation> page = page(q);
        LambdaQueryWrapper<Reservation> w = baseFilter(q).eq(Reservation::getMemberId, u.getUserId());
        reservationMapper.selectPage(page, w);
        enrich(page.getRecords());
        return PageVO.of(page);
    }

    @Override
    public PageVO<Reservation> adminPage(ReservationQuery q) {
        Page<Reservation> page = page(q);
        LambdaQueryWrapper<Reservation> w = baseFilter(q);
        if (q.getMemberId() != null) w.eq(Reservation::getMemberId, q.getMemberId());
        reservationMapper.selectPage(page, w);
        enrich(page.getRecords());
        return PageVO.of(page);
    }

    @Override
    public void markUsed(Long id) {
        Reservation r = reservationMapper.selectById(id);
        if (r == null) throw new BizException(ResultCode.NOT_FOUND, "预约不存在");
        if (!"BOOKED".equals(r.getStatus())) throw new BizException(ResultCode.BAD_REQUEST, "仅 BOOKED 可标记为 USED");
        r.setStatus("USED");
        reservationMapper.updateById(r);
    }

    @Override
    public void deleteByAdmin(Long id) {
        if (reservationMapper.deleteById(id) == 0) {
            throw new BizException(ResultCode.NOT_FOUND, "预约不存在");
        }
    }

    private Page<Reservation> page(ReservationQuery q) {
        return new Page<>(Math.max(q.getPage(), 1), Math.min(Math.max(q.getSize(), 1), 200));
    }

    private LambdaQueryWrapper<Reservation> baseFilter(ReservationQuery q) {
        LambdaQueryWrapper<Reservation> w = new LambdaQueryWrapper<Reservation>()
                .orderByDesc(Reservation::getReserveDate)
                .orderByAsc(Reservation::getTimeSlot);
        if (StrUtil.isNotBlank(q.getStatus())) w.eq(Reservation::getStatus, q.getStatus());
        if (q.getDateFrom() != null) w.ge(Reservation::getReserveDate, q.getDateFrom());
        if (q.getDateTo() != null) w.le(Reservation::getReserveDate, q.getDateTo());
        return w;
    }

    private void validateDate(LocalDate date) {
        LocalDate today = LocalDate.now();
        if (date.isBefore(today)) throw new BizException(ResultCode.BAD_REQUEST, "不能预约过去的日期");
        if (date.isAfter(today.plusDays(props.getAheadDays() - 1L))) {
            throw new BizException(ResultCode.BAD_REQUEST, "最多可预约 " + props.getAheadDays() + " 天内");
        }
    }

    private void enrich(List<Reservation> list) {
        if (list == null || list.isEmpty()) return;
        Set<Long> ids = list.stream().map(Reservation::getMemberId).filter(Objects::nonNull).collect(Collectors.toSet());
        if (ids.isEmpty()) return;
        Map<Long, String> map = memberMapper.selectBatchIds(ids).stream()
                .collect(Collectors.toMap(Member::getId, m -> StrUtil.blankToDefault(m.getRealName(), m.getUsername()), (a, b) -> a));
        list.forEach(r -> r.setMemberName(map.get(r.getMemberId())));
    }
}
