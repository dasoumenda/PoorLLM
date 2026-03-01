package com.example.ai.model;

import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

import java.util.List;

@Document(collection = "chunks")
public class DocumentChunk {

    @Id
    private String id;

    private String content;

    private List<Float> embedding;

    public DocumentChunk() {}

    public DocumentChunk(String content, List<Float> embedding) {
        this.content = content;
        this.embedding = embedding;
    }

    public String getContent() { return content; }
    public List<Float> getEmbedding() { return embedding; }
}