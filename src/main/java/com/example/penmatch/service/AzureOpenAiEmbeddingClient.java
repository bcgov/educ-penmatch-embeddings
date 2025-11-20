package com.example.penmatch.service;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;

import java.util.ArrayList;
import java.util.List;

@Service
public class AzureOpenAiEmbeddingClient implements EmbeddingClient {

    private final RestClient restClient;
    private final String deploymentName;
    private final String apiVersion;

    public AzureOpenAiEmbeddingClient(
            @Value("${azure.openai.endpoint}") String endpoint,                // e.g. https://my-openai-name.openai.azure.com
            @Value("${azure.openai.api-key}") String apiKey,
            @Value("${azure.openai.deployment-name}") String deploymentName,   // your embedding deployment name
            @Value("${azure.openai.api-version:2023-05-15}") String apiVersion
    ) {
        this.deploymentName = deploymentName;
        this.apiVersion = apiVersion;

        this.restClient = RestClient.builder()
                .baseUrl(endpoint)
                .defaultHeader("api-key", apiKey)
                .build();
    }

    @Override
    public float[] createEmbedding(String input) {
        List<float[]> result = createEmbeddings(List.of(input));
        return result.get(0);
    }

    @Override
    public List<float[]> createEmbeddings(List<String> inputs) {
        if (inputs == null || inputs.isEmpty()) {
            return List.of();
        }

        EmbeddingRequest request = new EmbeddingRequest(inputs);

        EmbeddingResponse response = restClient.post()
                .uri("/openai/deployments/{deployment}/embeddings?api-version={apiVersion}",
                        deploymentName, apiVersion)
                .body(request)
                .retrieve()
                .body(EmbeddingResponse.class);

        if (response == null || response.getData() == null) {
            throw new IllegalStateException("Azure OpenAI embeddings response was null or empty");
        }

        List<float[]> vectors = new ArrayList<>();
        for (EmbeddingData d : response.getData()) {
            List<Double> emb = d.getEmbedding();
            float[] arr = new float[emb.size()];
            for (int i = 0; i < emb.size(); i++) {
                arr[i] = emb.get(i).floatValue();
            }
            vectors.add(arr);
        }

        // Azure returns data sorted by "index" field;
        // this mapping assumes Azure preserves the order of inputs (which it does
        // as long as we send them in one request).
        return vectors;
    }

    // ====== DTOs ======

    // For Azure /deployments/.../embeddings, usually "input" is required.
    // Model is inferred from the deployment, so we don't need to send "model" in body.
    public static class EmbeddingRequest {
        private final List<String> input;

        public EmbeddingRequest(List<String> input) {
            this.input = input;
        }

        public List<String> getInput() {
            return input;
        }
    }

    public static class EmbeddingResponse {
        private List<EmbeddingData> data;

        public List<EmbeddingData> getData() {
            return data;
        }

        public void setData(List<EmbeddingData> data) {
            this.data = data;
        }
    }

    public static class EmbeddingData {
        private int index;
        private List<Double> embedding;

        public int getIndex() {
            return index;
        }

        public void setIndex(int index) {
            this.index = index;
        }

        public List<Double> getEmbedding() {
            return embedding;
        }

        public void setEmbedding(List<Double> embedding) {
            this.embedding = embedding;
        }
    }
}
