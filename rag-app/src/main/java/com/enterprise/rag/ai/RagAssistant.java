package com.enterprise.rag.ai;

import dev.langchain4j.service.MemoryId;
import dev.langchain4j.service.SystemMessage;
import dev.langchain4j.service.UserMessage;

/**
 * RAG 对话入口：内置检索增强与 {@link dev.langchain4j.memory.ChatMemory}（由 Spring 注入的
 * {@link dev.langchain4j.service.memory.ChatMemoryProvider} 提供按会话隔离的记忆）。
 */
public interface RagAssistant {

    @SystemMessage(fromResource = "prompts/rag-system.txt")
    String chat(@MemoryId String conversationId, @UserMessage String userMessage);
}
