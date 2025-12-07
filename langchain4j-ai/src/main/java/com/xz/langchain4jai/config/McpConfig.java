package com.xz.langchain4jai.config;

import dev.langchain4j.mcp.McpToolProvider;
import dev.langchain4j.mcp.client.DefaultMcpClient;
import dev.langchain4j.mcp.client.McpClient;
import dev.langchain4j.mcp.client.transport.McpTransport;
import dev.langchain4j.mcp.client.transport.http.HttpMcpTransport;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class McpConfig {

    @Bean
    public McpToolProvider mcpToolProvider() {

        McpTransport transport = HttpMcpTransport.builder()
                .sseUrl("http://localhost:3001/sse")
                .logRequests(true) // if you want to see the traffic in the log
                .logResponses(true)
                .build();


        McpClient mcpClient = DefaultMcpClient.builder()
                .key("MyMCPClient")
                .transport(transport)
                .build();

        return  McpToolProvider.builder()
                .mcpClients(mcpClient)
                .build();

    }
}
