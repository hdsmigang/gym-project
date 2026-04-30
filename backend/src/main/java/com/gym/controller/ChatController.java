package com.gym.controller;

import com.gym.common.Result;
import com.gym.dto.chat.ChatRequest;
import com.gym.dto.chat.ChatResponse;
import com.gym.entity.ChatMessage;
import com.gym.service.ChatService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.method.annotation.SseEmitter;

import java.util.List;
import java.util.Map;

@Tag(name = "50-AI 聊天(会员)", description = "DeepSeek 训练/饮食助手")
@RestController
@RequestMapping("/me/chat")
@RequiredArgsConstructor
public class ChatController {

    private final ChatService chatService;

    @Operation(summary = "非流式对话")
    @PostMapping
    public Result<ChatResponse> chat(@Valid @RequestBody ChatRequest req) {
        return Result.success(chatService.chat(req));
    }

    @Operation(summary = "流式对话 (SSE)；事件: session/delta/done/error")
    @PostMapping(value = "/stream", produces = MediaType.TEXT_EVENT_STREAM_VALUE)
    public SseEmitter stream(@Valid @RequestBody ChatRequest req) {
        SseEmitter emitter = new SseEmitter(0L);
        chatService.streamChat(req, emitter);
        return emitter;
    }

    @Operation(summary = "我的会话列表 (按最后活跃时间倒序)")
    @GetMapping("/sessions")
    public Result<List<Map<String, Object>>> sessions() {
        return Result.success(chatService.mySessions());
    }

    @Operation(summary = "某会话的历史消息 (按时间正序)")
    @GetMapping("/sessions/{sessionId}/messages")
    public Result<List<ChatMessage>> messages(@PathVariable String sessionId) {
        return Result.success(chatService.sessionMessages(sessionId));
    }
}
