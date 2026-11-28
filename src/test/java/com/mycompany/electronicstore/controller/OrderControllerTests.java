/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package com.mycompany.electronicstore.controller;

import com.mycompany.electronicstore.model.Commodity;
import com.mycompany.electronicstore.model.Order;
import com.mycompany.electronicstore.model.User;
import com.mycompany.electronicstore.service.OrderService;
import java.time.Instant;
import java.util.ArrayList;
import java.util.Collection;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;
import jakarta.servlet.ServletException;
import java.util.Arrays;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;
import static org.junit.jupiter.api.Assertions.assertIterableEquals;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mockito;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.config.CustomScopeConfigurer;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.context.annotation.Bean;
import org.springframework.context.support.SimpleThreadScope;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContext;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.oauth2.client.authentication.OAuth2AuthenticationToken;
import org.springframework.security.oauth2.client.registration.ClientRegistration;
import org.springframework.security.oauth2.core.oidc.OidcIdToken;
import org.springframework.security.oauth2.core.oidc.user.DefaultOidcUser;
import org.springframework.security.oauth2.core.oidc.user.OidcUser;
import org.springframework.security.test.web.servlet.setup.SecurityMockMvcConfigurers;
import org.springframework.security.web.servletapi.SecurityContextHolderAwareRequestFilter;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.context.junit.jupiter.SpringExtension;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.request.MockMvcRequestBuilders;
import org.springframework.test.web.servlet.result.MockMvcResultMatchers;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.context.WebApplicationContext;

/**
 *
 * @author dmytr
 */
@ExtendWith(SpringExtension.class)
@SpringBootTest(webEnvironment=SpringBootTest.WebEnvironment.MOCK)
@AutoConfigureMockMvc
public class OrderControllerTests {
    
    @Autowired
    private MockMvc mockMvc;
    @Autowired
    private OrderService orderService;
    @Autowired
    private WebApplicationContext context;
    @Autowired
    private List<Commodity> basket;
    @Autowired
    private static ClientRegistration clientRegistration;    
    @MockitoBean
    private JavaMailSender emailSender;;
    
    @TestConfiguration
    static class TestConfig{
        @Bean
        public CustomScopeConfigurer scopeConfigurer() {
            CustomScopeConfigurer configurer = new CustomScopeConfigurer();
            Map<String, Object> workflowScope = new HashMap<>();
            workflowScope.put("session", new SimpleThreadScope());
            configurer.setScopes(workflowScope);

            return configurer;
        }
    }
    
    @BeforeEach
    public void setUp() throws ServletException{
        Map<String, Object> claims=new HashMap<>();
        claims.put("groups", "ADMIN");
        claims.put("name", "Bob Robertson");
        claims.put("nickname", "Bob Robertson");
        claims.put("email", "bob@mail.com");
        OidcIdToken token=new OidcIdToken("12345", Instant.now(), Instant.now().plusSeconds(60),claims);
        SecurityContextHolder.getContext().setAuthentication(authenticationToken(token));
        SecurityContextHolderAwareRequestFilter authInjector= new SecurityContextHolderAwareRequestFilter();
        authInjector.afterPropertiesSet();
        mockMvc=MockMvcBuilders.webAppContextSetup(context)
                .apply(SecurityMockMvcConfigurers.springSecurity()).build();
        User user =new User();
        user.setFirstName("Bob");
        user.setLastName("Robertson");
        user.setEmail("bob@mail.com");
        user.setNickname("Bob");
        Authentication auth=new UsernamePasswordAuthenticationToken(user,
                "A12345#",Arrays.asList(new SimpleGrantedAuthority[]{new SimpleGrantedAuthority("ADMIN")}));
        SecurityContext securityContext=Mockito.mock(SecurityContext.class);
        Mockito.when(securityContext.getAuthentication()).thenReturn(auth);
        SecurityContextHolder.setContext(securityContext);      
    }
    
    @Test
    public void getAllTest() throws Exception{
        mockMvc.perform(MockMvcRequestBuilders.get("/orders/all"))
                .andExpect(MockMvcResultMatchers.status().isOk())
                .andExpect(MockMvcResultMatchers.model().attributeExists("orders"));
        List<Order> actualOrders=(List<Order>)mockMvc.perform(MockMvcRequestBuilders
                .get("/orders/all")).andReturn().getModelAndView().getModel().get("orders");
        assertIterableEquals(orderService.getAll().stream().map(o->o.getId())
                .collect(Collectors.toList()),actualOrders.stream().map(o->o.getId())
                .collect(Collectors.toList()));
    }
    
    @Test
    public void readTest() throws Exception{
        mockMvc.perform(MockMvcRequestBuilders.get("/orders/read/1"))
                .andExpect(MockMvcResultMatchers.status().isOk())
                .andExpect(MockMvcResultMatchers.model().attributeExists("order"));
    }
    
    @Test
    public void readUnexistingOrderTest() throws Exception{
        mockMvc.perform(MockMvcRequestBuilders.get("/orders/read/-1"))
                .andExpect(MockMvcResultMatchers.status().is4xxClientError());
    }
    
    @Test
    public void deleteTest() throws Exception{
        mockMvc.perform(MockMvcRequestBuilders.get("/orders/delete/1"))
                .andExpect(MockMvcResultMatchers.status().is3xxRedirection());
    }
    
    @Test
    public void deleteUnexistingOrderTest() throws Exception{
        mockMvc.perform(MockMvcRequestBuilders.get("/orders/delete/-1"))
                .andExpect(MockMvcResultMatchers.status().is4xxClientError());
    }
    
    @Test
    @Transactional
    public void createTest() throws Exception{
        basket.addAll(orderService.getAll().get(0).getCommodities());        
        assertTrue(basket.size()>0);        
        Mockito.doNothing().when(Mockito.mock(JavaMailSender.class))
                .send(Mockito.isA(SimpleMailMessage.class));
        mockMvc.perform(MockMvcRequestBuilders.post("/orders/create")/*.session(mockSession)*/)
                .andExpect(MockMvcResultMatchers.status().is3xxRedirection());
        assertTrue(basket.size()==0);
    }
    
    @Test
    @Transactional
    public void removeTest() throws Exception{
        basket.addAll(orderService.getAll().get(0).getCommodities());
        int sizeBefore=basket.size();
        mockMvc.perform(MockMvcRequestBuilders.post("/orders/remove/1")
                .header("Referer", "/tv/all"))
                .andExpect(MockMvcResultMatchers.status().is3xxRedirection());
        assertEquals(sizeBefore-1, basket.size());
    }
    
    @Test
    public void filterTest() throws Exception{
        mockMvc.perform(MockMvcRequestBuilders.post("/orders/filter")
                .param("isExecuted", "true"))
                .andExpect(MockMvcResultMatchers.status().isOk());
         mockMvc.perform(MockMvcRequestBuilders.post("/orders/filter")
                .param("isExecuted", "All"))
                .andExpect(MockMvcResultMatchers.status().is3xxRedirection());
    }
    
    @Test
     public void executeTest() throws Exception{
        mockMvc.perform(MockMvcRequestBuilders.post("/orders/execute/1")
                .header("Referer", "/tv/all"))
                .andExpect(MockMvcResultMatchers.status().is3xxRedirection());
    }
     
     private OAuth2AuthenticationToken authenticationToken(OidcIdToken token){
         Collection<GrantedAuthority> authorities=new ArrayList<>();
         authorities.add(new SimpleGrantedAuthority("ROLE_ADMIN"));
         OidcUser user=new DefaultOidcUser(authorities, token, "nickname");
         return new OAuth2AuthenticationToken(user, authorities, "oidc");
     }
}
