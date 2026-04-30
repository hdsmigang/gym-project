package com.gym.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.gym.entity.Course;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

@Mapper
public interface CourseMapper extends BaseMapper<Course> {

    /**
     * 原子占位：仅当课程 OPEN 且未满时 enrolled+1。
     * @return affected rows (1 = 占位成功, 0 = 已满或已关闭)
     */
    @org.apache.ibatis.annotations.Update(
            "UPDATE course SET enrolled = enrolled + 1, update_time = NOW() " +
            "WHERE id = #{id} AND status = 'OPEN' AND enrolled < capacity AND deleted = 0"
    )
    int tryReserveSeat(@Param("id") Long id);

    /**
     * 释放占位：取消报名/退款时 enrolled-1（不低于 0）。
     */
    @org.apache.ibatis.annotations.Update(
            "UPDATE course SET enrolled = GREATEST(enrolled - 1, 0), update_time = NOW() WHERE id = #{id}"
    )
    int releaseSeat(@Param("id") Long id);
}
