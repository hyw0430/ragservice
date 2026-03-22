package com.enterprise.rag.service.impl;

import com.enterprise.rag.properties.RagProperties;
import com.enterprise.rag.domain.entity.IngestedDocumentEntity;
import com.enterprise.rag.repository.IngestedDocumentRepository;
import com.enterprise.rag.service.DocumentIngestionService;
import com.enterprise.rag.service.DocumentService;
import com.enterprise.rag.service.dto.IngestionResult;
import dev.langchain4j.data.embedding.Embedding;
import dev.langchain4j.data.segment.TextSegment;
import dev.langchain4j.model.embedding.EmbeddingModel;
import dev.langchain4j.model.output.Response;
import dev.langchain4j.store.embedding.EmbeddingStore;
import org.springframework.stereotype.Service;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.time.Instant;
import java.util.ArrayList;
import java.util.HexFormat;
import java.util.List;
import java.util.Objects;

/**
 * 核心入库逻辑：
 * <ul>
 *     <li>调用 {@link DocumentService} 完成 PDF/Markdown 解析与重叠窗口分片</li>
 *     <li>将切片按 batch 分组，使用 {@link java.util.stream.Stream#parallel()} 并行请求 Ollama Embedding</li>
 *     <li>对 {@link EmbeddingStore} 的写入做同步，避免 Milvus Java SDK 并发写入导致的不确定性</li>
 *     <li>多文件场景下，{@link #ingestAll(List)} 使用并行流提升吞吐（配合虚拟线程执行器处理阻塞 I/O）</li>
 * </ul>
 */
@Service
public class DocumentIngestionServiceImpl implements DocumentIngestionService {

    private final DocumentService documentService;
    private final EmbeddingModel embeddingModel;
    private final EmbeddingStore embeddingStore;
    private final IngestedDocumentRepository ingestedDocumentRepository;
    private final RagProperties ragProperties;

    public DocumentIngestionServiceImpl(
            DocumentService documentService,
            EmbeddingModel embeddingModel,
            EmbeddingStore embeddingStore,
            IngestedDocumentRepository ingestedDocumentRepository,
            RagProperties ragProperties) {
        this.documentService = documentService;
        this.embeddingModel = embeddingModel;
        this.embeddingStore = embeddingStore;
        this.ingestedDocumentRepository = ingestedDocumentRepository;
        this.ragProperties = ragProperties;
    }

    @Override
    public IngestionResult ingest(Path path) {
        Objects.requireNonNull(path, "path");
        if (!Files.isRegularFile(path)) {
            throw new IllegalArgumentException("Not a regular file: " + path);
        }

        List<TextSegment> segments = documentService.chunkDocument(path);
        if (segments.isEmpty()) {
            IngestedDocumentEntity saved = saveMetadata(path, 0);
            return new IngestionResult(saved.getId(), 0);
        }

        int batchSize = Math.max(1, ragProperties.getChunking().getEmbeddingBatchSize());
        List<List<TextSegment>> batches = partition(new ArrayList<>(segments), batchSize);

        batches.parallelStream().forEach(batch -> {
            Response<List<Embedding>> response = embeddingModel.embedAll(batch);
            List<Embedding> embeddings = response.content();
            synchronized (embeddingStore) {
                embeddingStore.addAll(embeddings, batch);
            }
        });

        IngestedDocumentEntity saved = saveMetadata(path, segments.size());
        return new IngestionResult(saved.getId(), segments.size());
    }

    @Override
    public List<IngestionResult> ingestAll(List<Path> paths) {
        Objects.requireNonNull(paths, "paths");
        return paths.parallelStream().map(this::ingest).toList();
    }

    private IngestedDocumentEntity saveMetadata(Path path, int chunkCount) {
        IngestedDocumentEntity entity = new IngestedDocumentEntity();
        entity.setFileName(path.getFileName().toString());
        entity.setSha256(sha256(path));
        entity.setChunkCount(chunkCount);
        entity.setCreatedAt(Instant.now());
        return ingestedDocumentRepository.save(entity);
    }

    private static String sha256(Path path) {
        try {
            byte[] bytes = Files.readAllBytes(path);
            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            byte[] hash = digest.digest(bytes);
            return HexFormat.of().formatHex(hash);
        } catch (IOException | NoSuchAlgorithmException e) {
            throw new IllegalStateException("Failed to hash file: " + path, e);
        }
    }

    private static <T> List<List<T>> partition(List<T> items, int size) {
        if (size <= 0) {
            throw new IllegalArgumentException("size must be positive");
        }
        List<List<T>> parts = new ArrayList<>();
        for (int i = 0; i < items.size(); i += size) {
            int end = Math.min(items.size(), i + size);
            parts.add(new ArrayList<>(items.subList(i, end)));
        }
        return parts;
    }
}
