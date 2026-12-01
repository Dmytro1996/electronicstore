/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package com.mycompany.electronicstore;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.env.Environment;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.web.SecurityFilterChain;

/**
 *
 * @author dmytr
 */
@Configuration
@EnableWebSecurity(debug = true)
@EnableMethodSecurity(
        prePostEnabled=true,
        securedEnabled=true,
        jsr250Enabled=true        
)
public class WebSecurityConfigurer {
    
    @Autowired
    private Environment env;
    
    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) {
        return http.authorizeHttpRequests(auth -> {auth.requestMatchers("/users/create","/index","/acc/**",
                "/tv/**","/laptop/**","/mobile/**",/*"/orders/**",*/"/javascript/**",
                "/aichat/**",
                "/images/**","/css/**", "/", "/WEB-INF/**").permitAll();
                auth.anyRequest().authenticated();}
        )
                .logout(logout -> logout.logoutSuccessUrl("/index"))
                .csrf(csfr -> csfr.disable())
                .build();
    }
}
