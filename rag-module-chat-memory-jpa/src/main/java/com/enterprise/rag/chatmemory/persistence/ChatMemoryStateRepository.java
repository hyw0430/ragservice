package com.enterprise.rag.chatmemory.persistence;

import org.springframework.data.jpa.repository.JpaRepository;

public interface ChatMemoryStateRepository extends JpaRepository<ChatMemoryStateEntity, String> {
}
