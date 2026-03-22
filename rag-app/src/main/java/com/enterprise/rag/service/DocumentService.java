package com.enterprise.rag.service;

import dev.langchain4j.data.segment.TextSegment;

import java.nio.file.Path;
import java.util.List;

/**
 * 文档解析与分片：通过 Apache Tika 支持 PDF、Office（Word/Excel/PPT 等）、HTML、文本、CSV 等主流格式；
 * 图片无文本层时需 OCR（另行扩展）。采用重叠窗口切片策略。
 */
public interface DocumentService {

    /**
     * 将本地文件解析为 {@link TextSegment} 列表（已包含重叠窗口）。
     */
    List<TextSegment> chunkDocument(Path path);
}
