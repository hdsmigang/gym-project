package com.gym.service;

import com.fasterxml.jackson.databind.JsonNode;
import com.gym.common.BizException;
import com.gym.common.ResultCode;
import com.gym.config.DeepSeekProperties;
import jakarta.annotation.PostConstruct;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.codec.ServerSentEvent;
import org.springframework.stereotype.Component;
import org.springframework.web.reactive.function.client.WebClient;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

import java.time.Duration;
import java.util.List;
import java.util.Map;

/** DeepSeek (OpenAI 兼容) HTTP 客户端 */
@Slf4j
@Component
@RequiredArgsConstructor
public class DeepSeekClient {

    private final DeepSeekProperties props;
    private WebClient webClient;

    @PostConstruct
    void init() {
        this.webClient = WebClient.builder()
                .baseUrl(props.getBaseUrl())
                .defaultHeader(HttpHeaders.AUTHORIZATION, "Bearer " + props.getApiKey())
                .defaultHeader(HttpHeaders.ACCEPT, MediaType.APPLICATION_JSON_VALUE)
                .build();
    }

    /** 非流式调用，返回 assistant 完整文本 */
    public String chat(List<Map<String, String>> messages) {
        if (props.getApiKey() == null || props.getApiKey().isBlank() || props.getApiKey().startsWith("sk-replace")) {
            throw new BizException(ResultCode.SERVER_ERROR, "DeepSeek API Key 未配置");
        }
        Map<String, Object> body = Map.of(
                "model", props.getModel(),
                "messages", messages,
                "stream", false
        );
        try {
            JsonNode resp = webClient.post()
                    .uri("/chat/completions")
                    .contentType(MediaType.APPLICATION_JSON)
                    .bodyValue(body)
                    .retrieve()
                    .bodyToMono(JsonNode.class)
                    .timeout(Duration.ofSeconds(props.getTimeoutSeconds()))
                    .block();
            if (resp == null) throw new BizException(ResultCode.SERVER_ERROR, "DeepSeek 无响应");
            return resp.path("choices").path(0).path("message").path("content").asText("");
        } catch (BizException e) {
            throw e;
        } catch (Exception e) {
            log.error("[DeepSeek.chat] failed", e);
            throw new BizException(ResultCode.SERVER_ERROR, "DeepSeek 调用失败: " + e.getMessage());
        }
    }

    /** 流式调用，返回 SSE 事件流。data 为 JSON 字符串或 [DONE]。 */
    public Flux<ServerSentEvent<String>> chatStream(List<Map<String, String>> messages) {
        if (props.getApiKey() == null || props.getApiKey().isBlank() || props.getApiKey().startsWith("sk-replace")) {
            return Flux.error(new BizException(ResultCode.SERVER_ERROR, "DeepSeek API Key 未配置"));
        }
        Map<String, Object> body = Map.of(
                "model", props.getModel(),
                "messages", messages,
                "stream", true
        );
        return webClient.post()
                .uri("/chat/completions")
                .contentType(MediaType.APPLICATION_JSON)
                .accept(MediaType.TEXT_EVENT_STREAM)
                .bodyValue(body)
                .retrieve()
                .bodyToFlux(new ParameterizedTypeReference<ServerSentEvent<String>>() {})
                .timeout(Duration.ofSeconds(props.getTimeoutSeconds()))
                .onErrorResume(e -> {
                    log.error("[DeepSeek.stream] failed", e);
                    return Mono.error(new BizException(ResultCode.SERVER_ERROR, "DeepSeek 流式调用失败: " + e.getMessage()));
                });
    }
}
