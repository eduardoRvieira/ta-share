package com.grupo5.ta_share.config;

import org.springframework.context.MessageSource;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.support.ReloadableResourceBundleMessageSource;

import java.nio.charset.StandardCharsets;
import java.util.Locale;

@Configuration // Indica ao Spring que esta classe possui configurações globais
public class MessageConfig {

    @Bean // Registra o gerenciador de mensagens reutilizáveis no container do Spring
    public MessageSource messageSource() {

        ReloadableResourceBundleMessageSource messageSource = new ReloadableResourceBundleMessageSource();
        
        messageSource.setBasename("classpath:i18n/messages"); // Aponta para o arquivo de mensagens em resources/i18n
        messageSource.setDefaultEncoding(StandardCharsets.UTF_8.name()); // Garante suporte a acentos (UTF-8)
        messageSource.setDefaultLocale(new Locale("pt", "BR")); // Define Português do Brasil como idioma padrão
        messageSource.setFallbackToSystemLocale(false); // Ignora o idioma do sistema operacional do servidor
        return messageSource;
    }
}