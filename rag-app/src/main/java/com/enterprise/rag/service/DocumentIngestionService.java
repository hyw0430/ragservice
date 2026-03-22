package com.enterprise.rag.service;

import com.enterprise.rag.service.dto.IngestionResult;

import java.nio.file.Path;
import java.util.List;

/**
 * 文档入库编排：并行切片批处理 + Milvus 向量写入 + JPA 元数据记录。
 */
public interface DocumentIngestionService {

    IngestionResult ingest(Path path);

    List<IngestionResult> ingestAll(List<Path> paths);
}
