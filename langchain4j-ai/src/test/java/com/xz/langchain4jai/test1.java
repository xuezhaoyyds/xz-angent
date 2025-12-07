package com.xz.langchain4jai;


import com.xz.langchain4jai.service.impl.ChatServiceImpl;
import dev.langchain4j.data.message.AiMessage;
import dev.langchain4j.data.message.ImageContent;
import dev.langchain4j.data.message.TextContent;
import dev.langchain4j.data.message.UserMessage;
import dev.langchain4j.memory.chat.MessageWindowChatMemory;
import dev.langchain4j.model.chat.request.ChatRequest;
import dev.langchain4j.model.chat.response.ChatResponse;
import dev.langchain4j.model.ollama.OllamaStreamingChatModel;
import dev.langchain4j.model.openai.OpenAiChatModel;
import dev.langchain4j.model.openai.OpenAiStreamingChatModel;
import dev.langchain4j.service.AiServices;
import dev.langchain4j.service.MemoryId;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import reactor.core.publisher.Flux;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.Base64;

import static dev.langchain4j.data.message.UserMessage.userMessage;

@SpringBootTest
public class test1 {

    @Test
    public void test() {
        OpenAiChatModel chatModel = OpenAiChatModel.builder().baseUrl("http://langchain4j.dev/demo/openai/v1")
                .apiKey("demo")
                .modelName("gpt-4o-mini")
                .build();
        String message = chatModel.chat("你好,你是谁");
        System.out.println(message);
    }

    @Test
    public void testRequest() {
        ChatRequest chatRequest = ChatRequest.builder()
                .modelName("qwen3-vl:8b")
                .temperature(0.1)
                .messages(new UserMessage("你好，你是谁")).build();
        OpenAiChatModel chatModel = OpenAiChatModel.builder()
                .baseUrl("http://localhost:11434/v1/")
                .modelName("qwen3-vl:8b")
                .build();
        ChatResponse chatResponse = chatModel.chat(chatRequest);
        AiMessage aiMessage = chatResponse.aiMessage();
        System.out.println(aiMessage);
    }

    private OpenAiChatModel chatModel;

    private OpenAiStreamingChatModel streamingChatModel;

    @BeforeEach
    void setUp() {
        chatModel = OpenAiChatModel.builder()
                .baseUrl("http://localhost:11434/v1/")
                .modelName("qwen3-vl:8b")
                .build();

        streamingChatModel = streamingChatModel = OpenAiStreamingChatModel.builder()
                .baseUrl("http://localhost:11434/v1/")
                .modelName("qwen3-vl:8b")
                .build();
    }


    @Test
    public void testOllamaDash() {

    }


    @Test
    public void testOllama() {
        OpenAiChatModel ollamaChatModel = OpenAiChatModel.builder()
                .baseUrl("http://localhost:11434/v1/")
                .modelName("qwen3-vl:8b")
                .build();
        String message = ollamaChatModel.chat("你好，你是谁");
        System.out.println(message);
    }


    @Test
    public void testImage() throws IOException {
        OpenAiChatModel openAiChatModel = OpenAiChatModel.builder()
                .baseUrl("http://localhost:11434/v1/")
                .modelName("gemma3:4b")
                .build();

        byte[] imageBytes = Files.readAllBytes(Paths.get("D:\\wo.png"));
        String base64Data = Base64.getEncoder().encodeToString(imageBytes);
        UserMessage userMessage = UserMessage.from(
                TextContent.from("帮我描述一下这图片"),
                ImageContent.from(base64Data, "image/jpg")
        );
        ChatResponse chat = openAiChatModel.chat(userMessage);
        System.out.println(chat);
    }

    @Test
    public void testChatMemory() {

        OpenAiChatModel openAiChatModel = OpenAiChatModel.builder()
                .baseUrl("http://localhost:11434/v1/")
                .modelName("qwen3-vl:8b")
                .build();

        MessageWindowChatMemory messageWindowChatMemory = MessageWindowChatMemory.withMaxMessages(10);

        messageWindowChatMemory.add(userMessage("你好，我叫薛钊"));

        AiMessage aiMessage = openAiChatModel.chat(messageWindowChatMemory.messages()).aiMessage();

        messageWindowChatMemory.add(aiMessage);

        messageWindowChatMemory.add(userMessage("我叫什么名字？"));

        AiMessage message = openAiChatModel.chat(messageWindowChatMemory.messages()).aiMessage();

        System.out.println(message);


    }


    @Test
    public void testPersonChatMemory() {
        interface Assistant {
            String chat(@MemoryId int memoryId, @dev.langchain4j.service.UserMessage String userMessage);
        }

        Assistant assistant = AiServices.builder(Assistant.class)
                .chatModel(chatModel)
                .chatMemoryProvider(memoryId -> MessageWindowChatMemory.withMaxMessages(10))
                .build();

        System.out.println(assistant.chat(1, "Hello, my name is Klaus"));
        // Hi Klaus! How can I assist you today?

        System.out.println(assistant.chat(2, "Hello, my name is Francine"));
        // Hello Francine! How can I assist you today?

        System.out.println(assistant.chat(1, "我叫什么?"));
        // Your name is Klaus.

        System.out.println(assistant.chat(2, "我叫什么?"));

    }


    @Test
    public void testAiServices() {

        OpenAiChatModel openAiChatModel = OpenAiChatModel.builder()
                .baseUrl("http://localhost:11434/v1/")
                .modelName("qwen3-vl:8b")
                .build();

        interface Assistant {
            String chat(String message);
        }

        Assistant assistant = AiServices.create(Assistant.class, openAiChatModel);
        String chat = assistant.chat("你好，你是谁");
        System.out.println(chat);


        interface Assistant2 {

            @dev.langchain4j.service.SystemMessage("你好，我是悠悠优品智能客服")
            String chat(String message);

            @dev.langchain4j.service.UserMessage("我叫薛钊")
            String chat1(String message);

        }

        Assistant2 assistant2 = AiServices.create(Assistant2.class, openAiChatModel);
        String chat1 = assistant2.chat("你好，你是谁");
        String chat2 = assistant2.chat1("我叫什么");
        System.out.println(chat1);
        System.out.println(chat2);

    }

    /*class TemperatureUnit{
        public static final String C = "C";
        public static final String F = "F";
    }

    class WeatherTools {

        @Tool("返回给定城市的天气")
        public String getWeather(@P("返回城市的天气") String city,TemperatureUnit temperatureUnit) {
            return "晴朗";
        }
    }


    @Test
    public void testTools() {
        List<ToolSpecification> toolSpecifications = ToolSpecifications.toolSpecificationsFrom(WeatherTools.class);

        OpenAiChatModel openAiChatModel = OpenAiChatModel.builder()
                .baseUrl("http://localhost:11434/v1/")
                .modelName("qwen3-vl:8b")
                .build();

        ChatRequest chatRequest = ChatRequest.builder()
                .toolSpecifications(toolSpecifications)
                .messages(UserMessage.from("北京今天的天气怎么样？"))
                .build();

        ChatResponse chatResponse = openAiChatModel.chat(chatRequest);
        AiMessage aiMessage = chatResponse.aiMessage();
        System.out.println(aiMessage);

    }*/

    @Autowired
    ChatServiceImpl chatService;

    interface StreamMyAssistant {
        Flux<String> chat(String message);
    }

    @Test
    public void test111111() {
        OllamaStreamingChatModel chatModel = OllamaStreamingChatModel.builder()
                .baseUrl("http://localhost:11434")
                .modelName("qwen3-vl:8b") // 使用正确的模型名称
                .build();
        StreamMyAssistant assistant = AiServices.create(StreamMyAssistant.class, chatModel);
        Flux<String> chat = assistant.chat("你好，你是谁");
        chat.toIterable().forEach(System.out::print);


    }


}
