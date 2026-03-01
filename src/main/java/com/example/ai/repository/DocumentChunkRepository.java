package com.example.ai.repository;

import com.example.ai.model.DocumentChunk;
import org.springframework.data.mongodb.repository.MongoRepository;

public interface DocumentChunkRepository
        extends MongoRepository<DocumentChunk, String> {
}