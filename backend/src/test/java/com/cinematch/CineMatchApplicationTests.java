package com.cinematch;

import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.ai.embedding.EmbeddingModel;
import org.springframework.ai.vectorstore.VectorStore;
import org.springframework.ai.chat.client.ChatClient;

@SpringBootTest
@ActiveProfiles("test")
class CineMatchApplicationTests {

    // Mock AI beans so context loads without real API keys in test
    @MockBean
    EmbeddingModel embeddingModel;

    @MockBean
    VectorStore vectorStore;

    @MockBean
    ChatClient chatClient;

    @Test
    void contextLoads() {
        // Verifies the Spring application context starts successfully
    }
}
