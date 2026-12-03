package com.cinematch.integration;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.ai.embedding.EmbeddingModel;
import org.springframework.ai.vectorstore.VectorStore;
import org.springframework.ai.chat.client.ChatClient;

import javax.sql.DataSource;
import java.sql.Connection;
import java.sql.ResultSet;
import java.util.HashSet;
import java.util.Set;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest
@ActiveProfiles("test")
class SchemaIntegrationTest {

    @Autowired
    DataSource dataSource;

    @MockBean
    EmbeddingModel embeddingModel;

    @MockBean
    VectorStore vectorStore;

    @MockBean(name = "chatClient")
    ChatClient chatClient;

    @Test
    void allTablesExist() throws Exception {
        Set<String> expectedTables = Set.of(
                "users", "movies", "movie_embeddings",
                "user_interactions", "recommendations"
        );

        Set<String> actualTables = new HashSet<>();
        try (Connection conn = dataSource.getConnection();
             ResultSet rs = conn.getMetaData().getTables(null, "public", null, new String[]{"TABLE"})) {
            while (rs.next()) {
                actualTables.add(rs.getString("TABLE_NAME").toLowerCase());
            }
        }

        assertThat(actualTables).containsAll(expectedTables);
    }

    @Test
    void interactionActionEnumExists() throws Exception {
        try (Connection conn = dataSource.getConnection();
             ResultSet rs = conn.createStatement().executeQuery(
                     "SELECT typname FROM pg_type WHERE typname = 'interaction_action'")) {
            assertThat(rs.next()).isTrue();
        }
    }
}
