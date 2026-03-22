package com.enterprise.rag.service.impl;

import com.enterprise.rag.properties.RagProperties;
import com.enterprise.rag.service.DocumentService;
import dev.langchain4j.data.document.Document;
import dev.langchain4j.data.document.DocumentSplitter;
import dev.langchain4j.data.document.Metadata;
import dev.langchain4j.data.document.loader.FileSystemDocumentLoader;
import dev.langchain4j.data.document.parser.apache.pdfbox.ApachePdfBoxDocumentParser;
import dev.langchain4j.data.document.splitter.DocumentSplitters;
import dev.langchain4j.data.segment.TextSegment;
import org.springframework.stereotype.Service;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Locale;

@Service
public class DocumentServiceImpl implements DocumentService {

    private final RagProperties ragProperties;

    public DocumentServiceImpl(RagProperties ragProperties) {
        this.ragProperties = ragProperties;
    }

    @Override
    public List<TextSegment> chunkDocument(Path path) {
        String lower = path.getFileName().toString().toLowerCase(Locale.ROOT);
        Document document = loadDocument(path, lower);

        DocumentSplitter splitter = DocumentSplitters.recursive(
                ragProperties.getChunking().getMaxSegmentChars(),
                ragProperties.getChunking().getMaxOverlapChars()
        );
        return splitter.split(document);
    }

    private static Document loadDocument(Path path, String lowerFileName) {
        if (lowerFileName.endsWith(".pdf")) {
            return FileSystemDocumentLoader.loadDocument(path, new ApachePdfBoxDocumentParser());
        }
        if (lowerFileName.endsWith(".md") || lowerFileName.endsWith(".markdown")) {
            try {
                String text = Files.readString(path, StandardCharsets.UTF_8);
                return Document.from(text, Metadata.from("source", path.getFileName().toString()));
            } catch (IOException e) {
                throw new IllegalStateException("Failed to read markdown: " + path, e);
            }
        }
        throw new IllegalArgumentException("Unsupported file type: " + path);
    }
}
