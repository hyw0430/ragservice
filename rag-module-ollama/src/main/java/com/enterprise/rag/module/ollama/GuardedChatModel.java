package com.enterprise.rag.module.ollama;

import dev.langchain4j.model.chat.ChatModel;
import dev.langchain4j.model.chat.request.ChatRequest;
import dev.langchain4j.model.chat.response.ChatResponse;

/**
 * 在 {@link ChatModel#chat(ChatRequest)} 外层套用 {@link OllamaCallGate}。
 */
public final class GuardedChatModel implements ChatModel {

    private final ChatModel delegate;
    private final OllamaCallGate gate;

    public GuardedChatModel(ChatModel delegate, OllamaCallGate gate) {
        this.delegate = delegate;
        this.gate = gate;
    }

    @Override
    public ChatResponse chat(ChatRequest chatRequest) {
        return gate.execute(() -> delegate.chat(chatRequest));
    }
}
