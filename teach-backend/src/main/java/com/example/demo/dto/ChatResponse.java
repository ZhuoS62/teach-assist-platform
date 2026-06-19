package com.example.demo.dto;

import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class ChatResponse {

    /** AI 回答内容 */
    private String answer;

    /** 使用的模型名称 */
    private String model;
}
