package com.gym.service;

import com.gym.dto.chat.ChatRequest;
import com.gym.dto.chat.ChatResponse;
import com.gym.entity.ChatMessage;
import org.springframework.web.servlet.mvc.method.annotation.SseEmitter;

import java.util.List;
import java.util.Map;

public interface ChatService {

    /** 非流式：同步等待 DeepSeek 返回，落库并返回完整文本 */
    ChatResponse chat(ChatRequest req);

    /** 流式：写入 SseEmitter，结束时落库 assistant 完整内容 */
    void streamChat(ChatRequest req, SseEmitter emitter);

    /** 当前会员的 session 列表 */
    List<Map<String, Object>> mySessions();

    /** 某 session 历史消息 */
    List<ChatMessage> sessionMessages(String sessionId);
}
