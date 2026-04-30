package com.gym.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.gym.entity.Reservation;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;

@Mapper
public interface ReservationMapper extends BaseMapper<Reservation> {

    /**
     * 锁定 (date, slot) 范围以防超额：通过对该范围加间隙锁/记录锁，
     * 同事务内后续 INSERT 才能被串行化。结果即当前已预约人数。
     */
    @Select("SELECT COUNT(*) FROM reservation " +
            "WHERE reserve_date = #{date} AND time_slot = #{slot} " +
            "AND status = 'BOOKED' AND deleted = 0 FOR UPDATE")
    long lockAndCount(@Param("date") LocalDate date, @Param("slot") String slot);

    /** 某日各 slot 的当前已预约人数 */
    @Select("SELECT time_slot AS slot, COUNT(*) AS cnt FROM reservation " +
            "WHERE reserve_date = #{date} AND status = 'BOOKED' AND deleted = 0 " +
            "GROUP BY time_slot")
    List<Map<String, Object>> countByDate(@Param("date") LocalDate date);
}
