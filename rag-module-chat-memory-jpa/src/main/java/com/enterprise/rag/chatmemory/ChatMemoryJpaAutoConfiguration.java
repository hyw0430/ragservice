package com.enterprise.rag.chatmemory;

import com.enterprise.rag.chatmemory.store.JpaChatMemoryStore;
import com.enterprise.rag.properties.RagProperties;
import dev.langchain4j.memory.chat.ChatMemoryProvider;
import dev.langchain4j.memory.chat.MessageWindowChatMemory;
import org.springframework.boot.autoconfigure.AutoConfiguration;
import org.springframework.boot.autoconfigure.condition.ConditionalOnBean;
import org.springframework.boot.autoconfigure.condition.ConditionalOnMissingBean;
import org.springframework.boot.autoconfigure.jdbc.DataSourceAutoConfiguration;
import org.springframework.context.annotation.Bean;

import javax.sql.DataSource;

@AutoConfiguration(after = DataSourceAutoConfiguration.class)
@ConditionalOnBean(DataSource.class)
public class ChatMemoryJpaAutoConfiguration {

    @Bean
    @ConditionalOnMissingBean(ChatMemoryProvider.class)
    ChatMemoryProvider chatMemoryProvider(RagProperties properties, JpaChatMemoryStore chatMemoryStore) {
        return memoryId -> MessageWindowChatMemory.builder()
                .id(memoryId)
                .maxMessages(properties.getChatMemory().getMaxMessages())
                .chatMemoryStore(chatMemoryStore)
                .build();
    }
}
