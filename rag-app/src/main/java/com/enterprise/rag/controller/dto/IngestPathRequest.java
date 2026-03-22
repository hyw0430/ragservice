package com.enterprise.rag.controller.dto;

import jakarta.validation.constraints.NotBlank;

public record IngestPathRequest(
        @NotBlank String absolutePath) {
}
