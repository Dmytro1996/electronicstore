/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.mycompany.electronicstore.service.impl;

import org.junit.jupiter.api.extension.ExtendWith;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.context.junit.jupiter.SpringExtension;
import com.mycompany.electronicstore.service.AiChatService;
import com.mycompany.electronicstore.service.impl.AiChatServiceImpl;
import java.util.function.Consumer;
import org.junit.jupiter.api.BeforeAll;
import org.mockito.Mockito;
import org.springframework.ai.chat.memory.ChatMemory;
import static org.junit.Assert.assertEquals;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.TestInstance;
import org.junit.jupiter.api.TestInstance.Lifecycle;
import org.mockito.InjectMocks;
import org.springframework.ai.chat.client.advisor.MessageChatMemoryAdvisor;
import org.springframework.ai.tool.ToolCallback;
import org.springframework.beans.factory.annotation.Qualifier;

/**
 *
 * @author User
 */
@ExtendWith(SpringExtension.class)
@TestInstance(Lifecycle.PER_CLASS)
public class AiChatServiceTests {    
    
    @MockitoBean
    private ChatClient chatClient;
    
    @MockitoBean
    private ChatClient.Builder chatClientBuilder;
    
    @MockitoBean
    private ChatMemory chatMemory;
    
    @MockitoBean
    @Qualifier("availableLaptops")
    private ToolCallback availableLaptops;
    
    @MockitoBean
    @Qualifier("availableMobileDevices")
    private ToolCallback availableMobileDevices;
    
    @MockitoBean
    @Qualifier("availableTelevisions")
    private ToolCallback availableTelevisions;
    
    @MockitoBean
    @Qualifier("availableAccesories")
    private ToolCallback availableAccesories;
    
    @MockitoBean
    @Qualifier("cartFillmentTool")
    private ToolCallback cartFillmentTool;
    
    @InjectMocks
    private AiChatService aiChatService;
    
    @BeforeAll
    public void init() {
        ChatClient.ChatClientRequestSpec chatClientRequestSpec = Mockito.mock(
                ChatClient.ChatClientRequestSpec.class);
        ChatClient.CallResponseSpec callResponseSpec = Mockito.mock(
                ChatClient.CallResponseSpec.class);
        Mockito.when(chatClientBuilder.defaultSystem(Mockito.isA(String.class)))
                .thenReturn(chatClientBuilder);
        Mockito.when(chatClientBuilder.defaultTools(availableLaptops, 
                availableMobileDevices, availableTelevisions, 
                availableAccesories, cartFillmentTool))
                .thenReturn(chatClientBuilder);
        Mockito.when(chatClientBuilder.defaultAdvisors(
                Mockito.isA(MessageChatMemoryAdvisor.class)))
                .thenReturn(chatClientBuilder);
        Mockito.when(chatClientBuilder.build()).thenReturn(chatClient);
        Mockito.when(chatClient.prompt("Hello world!"))
                .thenReturn(chatClientRequestSpec);
        Mockito.when(chatClientRequestSpec.advisors(
                Mockito.isA(Consumer.class)))
                .thenReturn(chatClientRequestSpec);
        Mockito.when(chatClientRequestSpec.call()).thenReturn(callResponseSpec);
        Mockito.when(callResponseSpec.content()).thenReturn("Hello!");
        aiChatService = new AiChatServiceImpl(chatClientBuilder, chatMemory,
            availableLaptops, availableMobileDevices, availableTelevisions, 
            availableAccesories, cartFillmentTool);
    }
    
    @Test
    public void testProccessMessage() {
        assertEquals(aiChatService.processMessage("Hello world!", "12345"), "Hello!");
    }
}
