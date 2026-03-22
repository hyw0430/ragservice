package com.enterprise.rag.repository;

import com.enterprise.rag.domain.entity.IngestedDocumentEntity;
import org.springframework.data.jpa.repository.JpaRepository;

public interface IngestedDocumentRepository extends JpaRepository<IngestedDocumentEntity, Long> {
}
