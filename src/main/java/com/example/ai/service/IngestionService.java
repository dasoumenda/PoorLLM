package com.example.ai.service;

import com.example.ai.model.DocumentChunk;
import com.example.ai.repository.DocumentChunkRepository;
import dev.langchain4j.model.embedding.EmbeddingModel;
import org.jsoup.Jsoup;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import jakarta.annotation.PostConstruct;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.util.ArrayList;
import java.util.List;

@Service
public class IngestionService {

    private final EmbeddingModel embeddingModel;
    private final DocumentChunkRepository repository;

    @Value("${ai.chunk-size}")
    private int chunkSize;

    @Value("${ai.chunk-overlap}")
    private int chunkOverlap;

    public IngestionService(EmbeddingModel embeddingModel,
                            DocumentChunkRepository repository) {
        this.embeddingModel = embeddingModel;
        this.repository = repository;
    }

    @PostConstruct
    public void ingestAllDocs() throws IOException {
        File docsFolder = new File("src/main/resources/docs/");
        File[] files = docsFolder.listFiles((dir, name) ->
                name.endsWith(".html") || name.endsWith(".txt"));
        if (files == null) return;

        for (File f : files) {
            String content = parseHtml(f);
            ingest(content);
        }
    }

    private void ingest(String content) {
        repository.deleteAll();

        List<String> chunks = chunkText(content, chunkSize, chunkOverlap);

        for (String chunk : chunks) {
            var embeddingResponse = embeddingModel.embed(chunk);

            // Convert float[] -> List<Float>
            float[] vectorArray = embeddingResponse.content().vector();
            List<Float> vectorList = new ArrayList<>();
            for (float f : vectorArray) vectorList.add(f);

            repository.save(new DocumentChunk(chunk, vectorList));
        }
    }

    private List<String> chunkText(String text, int size, int overlap) {
        List<String> chunks = new ArrayList<>();
        int start = 0;
        while (start < text.length()) {
            int end = Math.min(start + size, text.length());
            chunks.add(text.substring(start, end));
            start += (size - overlap);
        }
        return chunks;
    }

    private String parseHtml(File file) throws IOException {
        String html = Files.readString(file.toPath());
        return Jsoup.parse(html).text();
    }
}