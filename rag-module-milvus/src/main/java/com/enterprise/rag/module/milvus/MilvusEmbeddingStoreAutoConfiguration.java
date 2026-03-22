package com.enterprise.rag.module.milvus;

import com.enterprise.rag.properties.RagProperties;
import dev.langchain4j.store.embedding.EmbeddingStore;
import dev.langchain4j.store.embedding.milvus.MilvusEmbeddingStore;
import io.milvus.common.clientenum.ConsistencyLevelEnum;
import io.milvus.param.IndexType;
import io.milvus.param.MetricType;
import org.springframework.boot.autoconfigure.AutoConfiguration;
import org.springframework.boot.autoconfigure.condition.ConditionalOnMissingBean;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.context.annotation.Bean;

@AutoConfiguration
@ConditionalOnProperty(prefix = "rag.milvus", name = "enabled", havingValue = "true", matchIfMissing = true)
public class MilvusEmbeddingStoreAutoConfiguration {

    @Bean
    @ConditionalOnMissingBean(EmbeddingStore.class)
    EmbeddingStore embeddingStore(RagProperties properties) {
        RagProperties.Milvus milvus = properties.getMilvus();
        MilvusTcpWait.waitUntilReady(
                milvus.getHost(),
                milvus.getPort(),
                milvus.getStartupWaitSeconds(),
                milvus.getStartupRetryIntervalMillis());

        MilvusEmbeddingStore.Builder builder = MilvusEmbeddingStore.builder()
                .host(milvus.getHost())
                .port(milvus.getPort())
                .collectionName(milvus.getCollectionName())
                .dimension(milvus.getDimension())
                .indexType(resolveIndexType(milvus.getIndexType()))
                .metricType(resolveMetricType(milvus.getMetricType()))
                .autoFlushOnInsert(milvus.isAutoFlushOnInsert())
                .consistencyLevel(ConsistencyLevelEnum.EVENTUALLY);

        if (milvus.getUsername() != null && !milvus.getUsername().isBlank()) {
            builder.username(milvus.getUsername()).password(milvus.getPassword());
        }

        return builder.build();
    }

    private static IndexType resolveIndexType(String raw) {
        if (raw == null || raw.isBlank()) {
            return IndexType.FLAT;
        }
        return switch (raw.trim().toUpperCase()) {
            case "FLAT" -> IndexType.FLAT;
            case "IVF_FLAT" -> IndexType.IVF_FLAT;
            case "HNSW" -> IndexType.HNSW;
            default -> IndexType.FLAT;
        };
    }

    private static MetricType resolveMetricType(String raw) {
        if (raw == null || raw.isBlank()) {
            return MetricType.COSINE;
        }
        return switch (raw.trim().toUpperCase()) {
            case "COSINE" -> MetricType.COSINE;
            case "L2" -> MetricType.L2;
            case "IP" -> MetricType.IP;
            default -> MetricType.COSINE;
        };
    }
}
