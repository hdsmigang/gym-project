package com.gym.config;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

@Data
@Component
@ConfigurationProperties(prefix = "gym.deepseek")
public class DeepSeekProperties {
    private String baseUrl = "https://api.deepseek.com";
    private String apiKey;
    private String model = "deepseek-chat";
    private int timeoutSeconds = 60;

    /** 默认系统提示，可被请求覆盖 */
    private String systemPrompt = "你是一个专业的健身房 AI 助理，专注于健身训练计划与运动饮食建议。" +
            "请根据用户当前的目标和身体情况给出具体、可执行的建议；涉及医疗、伤病、慢病等问题时，提醒用户咨询专业医生。" +
            "回答使用简体中文。";
}
