package com.gym.dto.chat;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Data;

@Data
@Schema(description = "AI 聊天请求")
public class ChatRequest {

    @Schema(description = "会话 ID; 为空则后端生成新的并返回")
    private String sessionId;

    @NotBlank
    @Size(max = 4000)
    @Schema(description = "用户消息")
    private String message;
}
