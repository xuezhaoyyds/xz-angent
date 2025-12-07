package com.xz.langchain4jai.controller;


import com.xz.langchain4jai.enet.ChatRequest;
import com.xz.langchain4jai.enet.WeatherDetail;
import com.xz.langchain4jai.service.ChatService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.RestController;
import reactor.core.publisher.Flux;

@RestController
@RequestMapping("/api")
public class ChatController {

    @Autowired
    private ChatService chatService;

    //智能对话机器人
    /*@RequestMapping(value = "/chat",method = RequestMethod.POST)
    public String Chat(@RequestBody String message){

        String chat = chatService.chat(message);

        return chat;
    }*/



    @RequestMapping(value = "/chat",method = RequestMethod.POST)
    public Flux<String> Chat(@RequestBody ChatRequest chatRequest){
        Flux<String> chat = chatService.chat(chatRequest);
        return chat;
    }




}
