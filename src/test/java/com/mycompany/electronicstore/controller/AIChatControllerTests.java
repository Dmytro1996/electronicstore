/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.mycompany.electronicstore.controller;

import org.junit.jupiter.api.extension.ExtendWith;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.test.context.junit.jupiter.SpringExtension;
import org.springframework.test.web.servlet.MockMvc;
import com.mycompany.electronicstore.service.AiChatService;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.request.MockMvcRequestBuilders;
import org.springframework.test.web.servlet.result.MockMvcResultMatchers;

/**
 *
 * @author User
 */
@ExtendWith(SpringExtension.class)
@SpringBootTest(webEnvironment=SpringBootTest.WebEnvironment.MOCK)
@AutoConfigureMockMvc
public class AIChatControllerTests {
    
    @Autowired
    private MockMvc mockMvc;
    
    @MockitoBean
    private AiChatService aiChatService;
    
    @Test
    public void receiveMessageTest() throws Exception {
        aiChatService = Mockito.mock(AiChatService.class);
        Mockito.when(aiChatService.processMessage("Hello world!", "12345"))
                .thenReturn("Hello!");
        mockMvc.perform(MockMvcRequestBuilders.post("/aichat/send-message")
                .param("message", "Hello world!"))
                .andExpect(MockMvcResultMatchers.status().isOk());
    }
}
