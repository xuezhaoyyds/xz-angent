package com.xz.langchain4jai.service.impl;

import com.xz.langchain4jai.config.AiConfig;
import com.xz.langchain4jai.enet.ChatRequest;
import com.xz.langchain4jai.service.ChatService;
import dev.langchain4j.model.ollama.OllamaChatModel;
import dev.langchain4j.model.ollama.OllamaStreamingChatModel;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Flux;

@Service
public class ChatServiceImpl implements ChatService {

    /*@Autowired
    private OllamaChatModel chatModel;

    @Autowired
    private OllamaStreamingChatModel chatStreamingModel;*/

    @Autowired
    private AiConfig.MyAssistant myAssistant;




    public Flux<String> chat(ChatRequest chatRequest) {
        return myAssistant.chat(chatRequest.message(), chatRequest.userId());
    }

}

