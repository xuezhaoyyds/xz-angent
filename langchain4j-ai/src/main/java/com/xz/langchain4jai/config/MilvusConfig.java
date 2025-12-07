package com.xz.langchain4jai.config;

import dev.langchain4j.store.embedding.milvus.MilvusEmbeddingStore;
import io.milvus.v2.client.ConnectConfig;
import io.milvus.v2.client.MilvusClientV2;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class MilvusConfig {

    /*@Bean
    public MilvusClientV2 getMilvusClient() {
        ConnectConfig connect = ConnectConfig.builder()
                .uri("http://60.205.140.240:19530")
                .username("root")
                .password("Milvus")
                .dbName("Test")
                .build();

        return new MilvusClientV2(connect);
    }*/

    @Bean
    public MilvusEmbeddingStore getMilvusEmbeddingStore() {
        return MilvusEmbeddingStore.builder()
                .uri("http://60.205.140.240:19530")
                .username("root")
                .password("Milvus")
                .databaseName("Test")
                .dimension(1024)
                .collectionName("fund")
                .build();
    }
}
