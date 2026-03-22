package com.enterprise.rag.controller;

import com.enterprise.rag.ai.RagAssistant;
import com.enterprise.rag.common.Result;
import com.enterprise.rag.controller.dto.ChatRequest;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/chat")
public class RagChatController {

    private final RagAssistant ragAssistant;

    public RagChatController(RagAssistant ragAssistant) {
        this.ragAssistant = ragAssistant;
    }

    @PostMapping
    public Result<String> chat(@Valid @RequestBody ChatRequest request) {
        String answer = ragAssistant.chat(request.conversationId(), request.message());
        return Result.success(answer);
    }
}
