package com.gym.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.gym.entity.ChatMessage;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.util.List;
import java.util.Map;

@Mapper
public interface ChatMessageMapper extends BaseMapper<ChatMessage> {

    /** 列出某会员的所有 session 概览（按最后活跃时间倒序） */
    @Select("SELECT session_id AS sessionId, " +
            "       MAX(create_time) AS lastTime, " +
            "       MIN(create_time) AS firstTime, " +
            "       COUNT(*) AS msgCount " +
            "FROM chat_message WHERE member_id = #{memberId} " +
            "GROUP BY session_id ORDER BY MAX(create_time) DESC LIMIT 50")
    List<Map<String, Object>> listSessions(@Param("memberId") Long memberId);
}
