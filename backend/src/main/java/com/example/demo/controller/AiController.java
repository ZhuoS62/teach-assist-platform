package com.example.demo.controller;

import com.example.demo.constant.Constants;
import com.example.demo.dto.ChatRequest;
import com.example.demo.dto.ChatResponse;
import com.example.demo.dto.Result;
import com.example.demo.entity.AiMessage;
import com.example.demo.service.AiService;
import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/ai")
@RequiredArgsConstructor
public class AiController {

    private final AiService aiService;
    private final HttpServletRequest httpRequest;

    @PostMapping("/chat")
    public Result<ChatResponse> chat(@RequestBody ChatRequest request) {
        Object userId = httpRequest.getAttribute(Constants.REQUEST_USER_ID);
        if (userId != null) {
            request.setUserId(Long.valueOf(userId.toString()));
        }
        return Result.ok(aiService.chat(request));
    }

    @GetMapping("/history")
    public Result<List<AiMessage>> history(@RequestParam(required = false) Long courseId) {
        Object userId = httpRequest.getAttribute(Constants.REQUEST_USER_ID);
        if (userId == null) {
            return Result.fail(401, "请先登录");
        }
        return Result.ok(aiService.history(Long.valueOf(userId.toString()), courseId));
    }
}
