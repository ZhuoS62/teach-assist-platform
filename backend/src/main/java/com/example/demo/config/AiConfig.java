package com.example.demo.config;

import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.client.RestTemplate;

@Configuration
public class AiConfig {

    @Bean
    public RestTemplate restTemplate() {
        return new RestTemplate();
    }

    @Bean
    @ConfigurationProperties(prefix = "ai")
    public AiProperties aiProperties() {
        return new AiProperties();
    }

    public static class AiProperties {
        /** API Key */
        private String apiKey = "";
        /** 模型名称 */
        private String model = "qwen-turbo";
        /** API地址 */
        private String baseUrl = "https://dashscope.aliyuncs.com/compatible-mode/v1";
        /** 系统提示词 */
        private String systemPrompt = "你是高校教辅平台的AI助教，负责回答学生关于课程的问题。"
                + "请用简洁、准确的中文回答，引导学生思考，而非直接给出答案。";

        public String getApiKey() { return apiKey; }
        public void setApiKey(String apiKey) { this.apiKey = apiKey; }
        public String getModel() { return model; }
        public void setModel(String model) { this.model = model; }
        public String getBaseUrl() { return baseUrl; }
        public void setBaseUrl(String baseUrl) { this.baseUrl = baseUrl; }
        public String getSystemPrompt() { return systemPrompt; }
        public void setSystemPrompt(String systemPrompt) { this.systemPrompt = systemPrompt; }
    }
}
