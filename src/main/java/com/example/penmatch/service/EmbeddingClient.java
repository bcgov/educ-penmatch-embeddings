package com.example.penmatch.service;

import java.util.List;

public interface EmbeddingClient {

    // Convenience for single input
    float[] createEmbedding(String input);

    // Batch API – returns one vector per input, in the same order
    List<float[]> createEmbeddings(List<String> inputs);
}
