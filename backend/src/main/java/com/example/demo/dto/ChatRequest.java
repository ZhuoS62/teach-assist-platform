package com.example.demo.dto;

import lombok.Data;

@Data
public class ChatRequest {

    /** 用户问题 */
    private String question;

    /** 可选：关联课程ID */
    private Long courseId;

    /** 当前用户ID，由后端从token中注入 */
    private Long userId;
}
