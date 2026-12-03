package com.grupo5.ta_share.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;

@Configuration
@EnableWebSecurity // Ativa as configurações de segurança web do Spring Security
public class SecurityConfig {

    @Bean // Disponibiliza o algoritmo BCrypt para criptografar senhas antes de salvar no banco
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    @Bean // Configura o filtro de segurança das requisições HTTP da API
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        http
                .csrf(csrf -> csrf.disable()) // Desabilita proteção CSRF (padrão para APIs REST)
                .authorizeHttpRequests(auth -> auth
                        .requestMatchers("/api/usuarios/**").permitAll() // Libera rotas de usuários
                        .requestMatchers("/api/categorias/**", "/api/equipamentos/**").permitAll() // Libera consultas de categorias e equipamentos
                        .anyRequest().permitAll() // Libera as demais rotas durante o desenvolvimento/integração
                );

        return http.build();
    }
}