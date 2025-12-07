package com.xz.langchain4jai.service;

import com.xz.langchain4jai.enet.ChatRequest;
import com.xz.langchain4jai.enet.WeatherDetail;
import reactor.core.publisher.Flux;

public interface ChatService {

    //String chat(String message);
    Flux<String> chat(ChatRequest chatRequest);

}
