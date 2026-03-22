package com.enterprise.rag.config;

import com.enterprise.rag.ai.RagAssistant;
import dev.langchain4j.model.chat.ChatModel;
import dev.langchain4j.rag.content.retriever.ContentRetriever;
import dev.langchain4j.service.AiServices;
import dev.langchain4j.memory.chat.ChatMemoryProvider;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class RagAssistantConfiguration {

    @Bean
    RagAssistant ragAssistant(
            ChatModel chatModel,
            ContentRetriever contentRetriever,
            ChatMemoryProvider chatMemoryProvider) {
        return AiServices.builder(RagAssistant.class)
                .chatModel(chatModel)
                .contentRetriever(contentRetriever)
                .chatMemoryProvider(chatMemoryProvider)
                .build();
    }
}
