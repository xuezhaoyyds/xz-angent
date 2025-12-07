package com.xz.langchain4jai.rag.config;

import dev.langchain4j.data.document.Document;
import dev.langchain4j.data.document.loader.FileSystemDocumentLoader;
import dev.langchain4j.data.document.parser.TextDocumentParser;
import dev.langchain4j.data.document.splitter.DocumentByParagraphSplitter;
import dev.langchain4j.data.segment.TextSegment;
import dev.langchain4j.model.ollama.OllamaEmbeddingModel;
import dev.langchain4j.rag.content.retriever.ContentRetriever;
import dev.langchain4j.rag.content.retriever.EmbeddingStoreContentRetriever;
import dev.langchain4j.store.embedding.EmbeddingStoreIngestor;
import dev.langchain4j.store.embedding.milvus.MilvusEmbeddingStore;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.ArrayList;
import java.util.List;

@Configuration
public class RagConfig {

    @Autowired
    private OllamaEmbeddingModel ollamaEmbeddingModel;

    @Autowired
    private MilvusEmbeddingStore milvusEmbeddingStore;


    @Bean
    public ContentRetriever contentRetriever() {
        //加载文档--- 选择文本解析器
        List<Document> documents = FileSystemDocumentLoader.loadDocuments("src/main/resources/docs", new TextDocumentParser());

        //文档切割
        DocumentByParagraphSplitter documentByParagraphSplitter =
                new DocumentByParagraphSplitter(500, 20);

        List<TextSegment> textSegments = documentByParagraphSplitter.splitAll(documents);
        /*List<Embedding> content = ollamaEmbeddingModel.embedAll(textSegments).content();

        List<String> strings = milvusEmbeddingStore.addAll(content);*/
        //文档转化
        List<Document> document = new ArrayList<>();
        for (TextSegment segment : textSegments) {
            Document from = Document.from(segment.text(), segment.metadata());
            document.add(from);
        }

        //文档嵌入器
        EmbeddingStoreIngestor embeddingStoreIngestor = EmbeddingStoreIngestor.builder()
                .embeddingModel(ollamaEmbeddingModel)
                .embeddingStore(milvusEmbeddingStore)
                .textSegmentTransformer(textSegment -> TextSegment.from(textSegment.metadata().getString("file_name")+"\n"+textSegment.text(), textSegment.metadata()))
                .build();

        //文档嵌入
        embeddingStoreIngestor.ingest(document);

        //内容加载器
        EmbeddingStoreContentRetriever contentRetriever = EmbeddingStoreContentRetriever.builder()
                .embeddingStore(milvusEmbeddingStore)
                .embeddingModel(ollamaEmbeddingModel)
                .maxResults(10)
                .minScore(0.7)
                .build();
        return contentRetriever;

    }

}
