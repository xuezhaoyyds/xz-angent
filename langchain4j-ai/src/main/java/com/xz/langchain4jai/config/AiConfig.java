package com.xz.langchain4jai.config;

import com.xz.langchain4jai.memory.MyChatMemoryStore;
import com.xz.langchain4jai.tools.WeatherTool;
import dev.langchain4j.mcp.McpToolProvider;
import dev.langchain4j.memory.chat.MessageWindowChatMemory;
import dev.langchain4j.model.ollama.OllamaStreamingChatModel;
import dev.langchain4j.rag.content.retriever.ContentRetriever;
import dev.langchain4j.service.AiServices;
import dev.langchain4j.service.MemoryId;
import dev.langchain4j.service.SystemMessage;
import dev.langchain4j.service.UserMessage;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import reactor.core.publisher.Flux;

@Configuration
public class AiConfig {

    @Autowired
    private MyChatMemoryStore myChatMemoryStore;

    @Autowired
    private ContentRetriever contentRetriever;

    @Autowired
    private McpToolProvider mcpToolProvider;


    public interface MyAssistant {
        @SystemMessage("你是爱财基金公司的智能客服助手")
        Flux<String> chat(@UserMessage String message, @MemoryId String memoryId);

    }

    @Bean
    public MyAssistant assistant(OllamaStreamingChatModel ollamaStreamingChatModel, WeatherTool weatherTool) {
        MessageWindowChatMemory windowChatMemory = MessageWindowChatMemory.withMaxMessages(10);
        MyAssistant myAssistant = AiServices.builder(MyAssistant.class)
                .contentRetriever(contentRetriever)
                .streamingChatModel(ollamaStreamingChatModel)
                .tools(weatherTool)
                .toolProvider(mcpToolProvider)
                .chatMemory(windowChatMemory)
                .chatMemoryProvider(memoryId ->
                            MessageWindowChatMemory.builder().maxMessages(5).id(memoryId)
                                    //.chatMemoryStore(myChatMemoryStore)
                                    .build())
                .build();
        return myAssistant;

    }

}
