package com.xz.langchain4jai.memory;

import com.alibaba.nacos.shaded.io.grpc.internal.JsonUtil;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.DeserializationFeature;
import com.fasterxml.jackson.databind.ObjectMapper;
import dev.langchain4j.data.message.ChatMessage;
import dev.langchain4j.data.message.UserMessage;
import dev.langchain4j.internal.Json;
import dev.langchain4j.store.memory.chat.ChatMemoryStore;
import lombok.SneakyThrows;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Lazy;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Component;

import java.util.Arrays;
import java.util.List;
import java.util.concurrent.TimeUnit;

@Component
public class MyChatMemoryStore implements ChatMemoryStore {

    private final RedisTemplate<String, Object> redisTemplate;

    @Autowired
    public MyChatMemoryStore(@Lazy RedisTemplate<String, Object> redisTemplate) {
        this.redisTemplate = redisTemplate;
    }

    private final String KEY = "chat:memory:";

    @SneakyThrows
    @Override
    public List<ChatMessage> getMessages(Object memoryId) {
        ObjectMapper objectMapper = new ObjectMapper();
        Object o = redisTemplate.opsForValue().get(KEY + memoryId);
        if(o == null){
            List<ChatMessage> defaultMessages = Arrays.asList(UserMessage.from("你好"));

            String s = objectMapper.writeValueAsString("你好");
            redisTemplate.opsForValue().set(KEY + memoryId, s, 60, TimeUnit.MINUTES);

            return defaultMessages;
        }
        String json = Json.toJson(o);
        List<ChatMessage> chatMessages = objectMapper.readValue(json, new TypeReference<List<ChatMessage>>() {
        });
        return chatMessages;
    }

    @SneakyThrows
    @Override
    public void updateMessages(Object memoryId, List<ChatMessage> list) {
        ObjectMapper objectMapper = new ObjectMapper();
        String s = objectMapper.writeValueAsString(list);
        redisTemplate.opsForValue().set(KEY + memoryId, s, 60, TimeUnit.MINUTES);
    }

    @Override
    public void deleteMessages(Object memoryId) {
        redisTemplate.delete(KEY + memoryId);
    }
}
