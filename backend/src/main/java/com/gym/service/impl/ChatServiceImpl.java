package com.gym.service.impl;

import cn.hutool.core.util.IdUtil;
import cn.hutool.core.util.StrUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.gym.common.BizException;
import com.gym.common.ResultCode;
import com.gym.config.DeepSeekProperties;
import com.gym.dto.chat.ChatRequest;
import com.gym.dto.chat.ChatResponse;
import com.gym.entity.ChatMessage;
import com.gym.mapper.ChatMessageMapper;
import com.gym.security.RoleGuard;
import com.gym.security.UserContext;
import com.gym.service.ChatService;
import com.gym.service.DeepSeekClient;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.web.servlet.mvc.method.annotation.SseEmitter;

import java.io.IOException;
import java.util.*;

@Slf4j
@Service
@RequiredArgsConstructor
public class ChatServiceImpl implements ChatService {

    /** 默认拉取最近 N 条消息作为上下文 */
    private static final int CONTEXT_WINDOW = 20;

    private final ChatMessageMapper chatMessageMapper;
    private final DeepSeekClient deepSeekClient;
    private final DeepSeekProperties deepSeekProperties;
    private final ObjectMapper objectMapper = new ObjectMapper();

    @Override
    public ChatResponse chat(ChatRequest req) {
        UserContext.CurrentUser u = RoleGuard.requireMember();
        String sessionId = ensureSession(req.getSessionId());

        persist(u.getUserId(), sessionId, "user", req.getMessage());
        List<Map<String, String>> messages = buildMessages(u.getUserId(), sessionId);

        String reply = deepSeekClient.chat(messages);
        persist(u.getUserId(), sessionId, "assistant", reply);

        return new ChatResponse(sessionId, reply);
    }

    @Override
    public void streamChat(ChatRequest req, SseEmitter emitter) {
        UserContext.CurrentUser u = RoleGuard.requireMember();
        String sessionId = ensureSession(req.getSessionId());

        persist(u.getUserId(), sessionId, "user", req.getMessage());
        List<Map<String, String>> messages = buildMessages(u.getUserId(), sessionId);

        StringBuilder accumulator = new StringBuilder();

        // 先告诉前端 sessionId
        try {
            emitter.send(SseEmitter.event().name("session").data(sessionId));
        } catch (IOException ignore) {}

        deepSeekClient.chatStream(messages).subscribe(
                evt -> {
                    String data = evt.data();
                    if (data == null) return;
                    if ("[DONE]".equals(data.trim())) return;
                    try {
                        JsonNode node = objectMapper.readTree(data);
                        String delta = node.path("choices").path(0).path("delta").path("content").asText("");
                        if (!delta.isEmpty()) {
                            accumulator.append(delta);
                            emitter.send(SseEmitter.event().name("delta").data(delta));
                        }
                    } catch (Exception e) {
                        log.warn("[Chat.stream] bad chunk: {}", data);
                    }
                },
                err -> {
                    log.error("[Chat.stream] error", err);
                    try {
                        emitter.send(SseEmitter.event().name("error").data(err.getMessage()));
                    } catch (IOException ignore) {}
                    emitter.completeWithError(err);
                },
                () -> {
                    String full = accumulator.toString();
                    if (StrUtil.isNotBlank(full)) {
                        persist(u.getUserId(), sessionId, "assistant", full);
                    }
                    try {
                        emitter.send(SseEmitter.event().name("done").data(""));
                    } catch (IOException ignore) {}
                    emitter.complete();
                }
        );
    }

    @Override
    public List<Map<String, Object>> mySessions() {
        UserContext.CurrentUser u = RoleGuard.requireMember();
        return chatMessageMapper.listSessions(u.getUserId());
    }

    @Override
    public List<ChatMessage> sessionMessages(String sessionId) {
        UserContext.CurrentUser u = RoleGuard.requireMember();
        if (StrUtil.isBlank(sessionId)) throw new BizException(ResultCode.BAD_REQUEST, "sessionId 必填");
        return chatMessageMapper.selectList(new LambdaQueryWrapper<ChatMessage>()
                .eq(ChatMessage::getMemberId, u.getUserId())
                .eq(ChatMessage::getSessionId, sessionId)
                .orderByAsc(ChatMessage::getId));
    }

    private String ensureSession(String sessionId) {
        return StrUtil.isBlank(sessionId) ? IdUtil.fastSimpleUUID() : sessionId;
    }

    private void persist(Long memberId, String sessionId, String role, String content) {
        ChatMessage m = new ChatMessage();
        m.setMemberId(memberId);
        m.setSessionId(sessionId);
        m.setRole(role);
        m.setContent(content);
        chatMessageMapper.insert(m);
    }

    private List<Map<String, String>> buildMessages(Long memberId, String sessionId) {
        List<ChatMessage> history = chatMessageMapper.selectList(new LambdaQueryWrapper<ChatMessage>()
                .eq(ChatMessage::getMemberId, memberId)
                .eq(ChatMessage::getSessionId, sessionId)
                .orderByDesc(ChatMessage::getId)
                .last("LIMIT " + CONTEXT_WINDOW));
        Collections.reverse(history);

        List<Map<String, String>> out = new ArrayList<>(history.size() + 1);
        out.add(Map.of("role", "system", "content", deepSeekProperties.getSystemPrompt()));
        for (ChatMessage m : history) {
            out.add(Map.of("role", m.getRole(), "content", m.getContent()));
        }
        return out;
    }
}
