package com.enterprise.rag.module.ollama;

import com.enterprise.rag.properties.RagProperties;
import dev.langchain4j.model.chat.ChatModel;
import dev.langchain4j.model.embedding.EmbeddingModel;
import dev.langchain4j.model.ollama.OllamaChatModel;
import dev.langchain4j.model.ollama.OllamaEmbeddingModel;
import org.springframework.boot.autoconfigure.AutoConfiguration;
import org.springframework.boot.autoconfigure.condition.ConditionalOnMissingBean;
import org.springframework.context.annotation.Bean;

import java.time.Duration;

@AutoConfiguration
public class OllamaModelsAutoConfiguration {

    @Bean
    OllamaCallGate ollamaCallGate(RagProperties properties) {
        return new OllamaCallGate(properties);
    }

    @Bean
    @ConditionalOnMissingBean(ChatModel.class)
    ChatModel chatModel(RagProperties properties, OllamaCallGate gate) {
        RagProperties.Ollama ollama = properties.getOllama();
        ChatModel raw = OllamaChatModel.builder()
                .baseUrl(ollama.getBaseUrl())
                .modelName(ollama.getChatModel())
                .timeout(Duration.ofSeconds(ollama.getRequestTimeoutSeconds()))
                .maxRetries(1)
                .build();
        return new GuardedChatModel(raw, gate);
    }

    @Bean
    @ConditionalOnMissingBean(EmbeddingModel.class)
    EmbeddingModel embeddingModel(RagProperties properties, OllamaCallGate gate) {
        RagProperties.Ollama ollama = properties.getOllama();
        EmbeddingModel raw = OllamaEmbeddingModel.builder()
                .baseUrl(ollama.getBaseUrl())
                .modelName(ollama.getEmbeddingModel())
                .timeout(Duration.ofSeconds(ollama.getEmbeddingRequestTimeoutSeconds()))
                .build();
        return new GuardedEmbeddingModel(raw, gate);
    }
}
