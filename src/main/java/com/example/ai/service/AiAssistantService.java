package com.example.ai.service;

import com.example.ai.model.DocumentChunk;
import com.example.ai.repository.DocumentChunkRepository;
import dev.langchain4j.model.chat.ChatLanguageModel;
import dev.langchain4j.model.embedding.EmbeddingModel;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class AiAssistantService {

    private final ChatLanguageModel chatModel;
    private final EmbeddingModel embeddingModel;
    private final DocumentChunkRepository repository;

    @Value("${ai.similarity-threshold}")
    private double similarityThreshold;

    @Value("${ai.top-k}")
    private int topK;

    public AiAssistantService(ChatLanguageModel chatModel,
                              EmbeddingModel embeddingModel,
                              DocumentChunkRepository repository) {
        this.chatModel = chatModel;
        this.embeddingModel = embeddingModel;
        this.repository = repository;
    }

    public String ask(String question) {

        var questionEmbedding = embeddingModel.embed(question);
        float[] questionVectorArray = questionEmbedding.content().vector();

        // Convert float[] -> List<Float>
        List<Float> questionVector = new ArrayList<>();
        for (float f : questionVectorArray) questionVector.add(f);

        List<DocumentChunk> chunks = repository.findAll();

        List<DocumentChunk> topChunks = chunks.stream()
                .map(c -> new ChunkScore(c, cosine(questionVector, c.getEmbedding())))
                .filter(cs -> cs.getScore() >= similarityThreshold)
                .sorted(Comparator.comparingDouble(ChunkScore::getScore).reversed())
                .limit(topK)
                .map(ChunkScore::getChunk)
                .collect(Collectors.toList());

        if (topChunks.isEmpty()) {
            return "No relevant information found in documentation.";
        }

        String context = topChunks.stream()
                .map(DocumentChunk::getContent)
                .collect(Collectors.joining("\n\n"));

        String prompt = """
                Answer the question using only the documentation below:

                Documentation:
                %s

                Question:
                %s
                """.formatted(context, question);

        return chatModel.generate(prompt);
    }

    private double cosine(List<Float> v1, List<Float> v2) {
        double dot = 0, norm1 = 0, norm2 = 0;
        for (int i = 0; i < v1.size(); i++) {
            dot += v1.get(i) * v2.get(i);
            norm1 += Math.pow(v1.get(i), 2);
            norm2 += Math.pow(v2.get(i), 2);
        }
        return dot / (Math.sqrt(norm1) * Math.sqrt(norm2));
    }

    private static class ChunkScore {
        private final DocumentChunk chunk;
        private final double score;

        public ChunkScore(DocumentChunk chunk, double score) {
            this.chunk = chunk;
            this.score = score;
        }

        public DocumentChunk getChunk() { return chunk; }
        public double getScore() { return score; }
    }
}