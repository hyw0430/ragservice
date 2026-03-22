package com.enterprise.rag.controller;

import com.enterprise.rag.common.Result;
import com.enterprise.rag.controller.dto.IngestPathRequest;
import com.enterprise.rag.service.DocumentIngestionService;
import com.enterprise.rag.service.dto.IngestionResult;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.nio.file.Path;

@RestController
@RequestMapping("/api/v1/documents")
public class DocumentIngestController {

    private final DocumentIngestionService documentIngestionService;

    public DocumentIngestController(DocumentIngestionService documentIngestionService) {
        this.documentIngestionService = documentIngestionService;
    }

    @PostMapping("/ingest")
    public Result<IngestionResult> ingest(@Valid @RequestBody IngestPathRequest request) {
        Path path = Path.of(request.absolutePath());
        IngestionResult result = documentIngestionService.ingest(path);
        return Result.success(result);
    }
}
