package com.cinematch.config;

import org.springframework.ai.embedding.EmbeddingModel;
import org.springframework.ai.vectorstore.redis.RedisVectorStore;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.env.Environment;

import io.micrometer.observation.ObservationRegistry;
import redis.clients.jedis.JedisPooled;

@Configuration
public class VectorStoreConfig {

    @Bean
    public RedisVectorStore vectorStore(
            @Qualifier("googleGenAiTextEmbedding") EmbeddingModel embeddingModel,
            Environment env,
            ObjectProvider<ObservationRegistry> observationRegistry) {

        String host = env.getProperty("spring.data.redis.host", "localhost");
        int port = env.getProperty("spring.data.redis.port", Integer.class, 6379);

        JedisPooled jedis = new JedisPooled(host, port);

        return RedisVectorStore.builder(jedis, embeddingModel)
                .indexName("movie-embeddings")
                .prefix("doc:")
                .metadataFields(
                        RedisVectorStore.MetadataField.tag("movieId"),
                        RedisVectorStore.MetadataField.text("title"),
                        RedisVectorStore.MetadataField.tag("releaseYear"),
                        RedisVectorStore.MetadataField.tag("language")
                )
                .initializeSchema(true)
                .observationRegistry(
                        observationRegistry.getIfUnique(() -> ObservationRegistry.NOOP))
                .build();
    }
}
