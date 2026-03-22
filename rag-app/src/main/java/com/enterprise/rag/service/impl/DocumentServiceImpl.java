package com.enterprise.rag.service.impl;

import com.enterprise.rag.document.TikaTextExtractor;
import com.enterprise.rag.properties.RagProperties;
import com.enterprise.rag.service.DocumentService;
import dev.langchain4j.data.document.Document;
import dev.langchain4j.data.document.DocumentSplitter;
import dev.langchain4j.data.document.Metadata;
import dev.langchain4j.data.document.splitter.DocumentSplitters;
import dev.langchain4j.data.segment.TextSegment;
import org.apache.tika.exception.TikaException;
import org.springframework.stereotype.Service;
import org.xml.sax.SAXException;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Objects;

@Service
public class DocumentServiceImpl implements DocumentService {

    private final RagProperties ragProperties;

    public DocumentServiceImpl(RagProperties ragProperties) {
        this.ragProperties = ragProperties;
    }

    @Override
    public List<TextSegment> chunkDocument(Path path) {
        Objects.requireNonNull(path, "path");
        if (!Files.isRegularFile(path)) {
            throw new IllegalArgumentException("Not a regular file: " + path);
        }
        String text;
        try {
            text = TikaTextExtractor.extract(path);
        } catch (IllegalArgumentException e) {
            throw e;
        } catch (IOException | TikaException | SAXException e) {
            throw new IllegalStateException("文档解析失败: " + path, e);
        }
        Document document = Document.from(text, Metadata.from("source", path.getFileName().toString()));
        DocumentSplitter splitter = DocumentSplitters.recursive(
                ragProperties.getChunking().getMaxSegmentChars(),
                ragProperties.getChunking().getMaxOverlapChars());
        return splitter.split(document);
    }
}
