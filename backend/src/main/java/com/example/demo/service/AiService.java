package com.example.demo.service;

import com.example.demo.dto.ChatRequest;
import com.example.demo.dto.ChatResponse;
import com.example.demo.entity.AiMessage;

import java.util.List;

public interface AiService {

    /**
     * AI 对话
     */
    ChatResponse chat(ChatRequest request);

    /**
     * 查询历史对话
     * @param userId 用户ID
     * @param courseId 课程ID（可选）
     */
    List<AiMessage> history(Long userId, Long courseId);
}
