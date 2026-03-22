package com.enterprise.rag.service.dto;

/**
 * 文档入库结果。
 */
public record IngestionResult(long recordId, int chunkCount) {
}
