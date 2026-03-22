package com.enterprise.rag.module.ollama;

import dev.langchain4j.data.embedding.Embedding;
import dev.langchain4j.data.segment.TextSegment;
import dev.langchain4j.model.embedding.EmbeddingModel;
import dev.langchain4j.model.output.Response;

import java.util.List;

/**
 * 在 {@link EmbeddingModel#embedAll(List)} 外层套用 {@link OllamaCallGate}。
 */
public final class GuardedEmbeddingModel implements EmbeddingModel {

    private final EmbeddingModel delegate;
    private final OllamaCallGate gate;

    public GuardedEmbeddingModel(EmbeddingModel delegate, OllamaCallGate gate) {
        this.delegate = delegate;
        this.gate = gate;
    }

    @Override
    public Response<List<Embedding>> embedAll(List<TextSegment> textSegments) {
        return gate.execute(() -> delegate.embedAll(textSegments));
    }

    @Override
    public int dimension() {
        return delegate.dimension();
    }

    @Override
    public String modelName() {
        return delegate.modelName();
    }
}
