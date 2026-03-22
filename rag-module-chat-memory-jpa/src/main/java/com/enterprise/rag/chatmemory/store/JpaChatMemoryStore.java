package com.enterprise.rag.chatmemory.store;

import com.enterprise.rag.chatmemory.persistence.ChatMemoryStateEntity;
import com.enterprise.rag.chatmemory.persistence.ChatMemoryStateRepository;
import dev.langchain4j.data.message.ChatMessage;
import dev.langchain4j.data.message.ChatMessageDeserializer;
import dev.langchain4j.data.message.ChatMessageSerializer;
import dev.langchain4j.store.memory.chat.ChatMemoryStore;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.List;

/**
 * 使用单表 JSON 持久化 LangChain4j 对话消息列表（与 {@link ChatMessageSerializer} 格式一致）。
 */
@Repository
public class JpaChatMemoryStore implements ChatMemoryStore {

    private final ChatMemoryStateRepository repository;

    public JpaChatMemoryStore(ChatMemoryStateRepository repository) {
        this.repository = repository;
    }

    @Override
    @Transactional(readOnly = true)
    public List<ChatMessage> getMessages(Object memoryId) {
        String id = memoryId.toString();
        return repository.findById(id)
                .map(row -> deserialize(row.getMessagesJson()))
                .orElseGet(List::of);
    }

    @Override
    @Transactional
    public void updateMessages(Object memoryId, List<ChatMessage> messages) {
        String id = memoryId.toString();
        String json = ChatMessageSerializer.messagesToJson(messages);
        ChatMemoryStateEntity entity = repository.findById(id).orElseGet(ChatMemoryStateEntity::new);
        entity.setMemoryId(id);
        entity.setMessagesJson(json);
        entity.setUpdatedAt(Instant.now());
        repository.save(entity);
    }

    @Override
    @Transactional
    public void deleteMessages(Object memoryId) {
        repository.deleteById(memoryId.toString());
    }

    private static List<ChatMessage> deserialize(String json) {
        if (json == null || json.isBlank()) {
            return List.of();
        }
        @SuppressWarnings("unchecked")
        List<ChatMessage> messages = (List<ChatMessage>) (List<?>) ChatMessageDeserializer.messagesFromJson(json);
        return messages;
    }
}
