package com.grupo5.ta_share.exception;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.MessageSource;
import org.springframework.context.i18n.LocaleContextHolder;
import org.springframework.http.HttpStatus;
import org.springframework.http.HttpStatusCode;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.server.ResponseStatusException;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Locale;
import java.util.Map;

// Intercepta globalmente as exceções lançadas por qualquer Controller da API
@RestControllerAdvice
public class GlobalExceptionHandler {

  // Injeta o gerenciador de mensagens traduzidas (MessageConfig)
  @Autowired
  private MessageSource messageSource;

  // Busca o texto da chave no arquivo messages.properties conforme o idioma atual
  private String msg(String key, Object... args) {
    Locale locale = LocaleContextHolder.getLocale();
    return messageSource.getMessage(key, args, locale);
  }

  // Trata erros lançados manualmente com status HTTP (ex: 401 no login)
  @ExceptionHandler(ResponseStatusException.class)
  public ResponseEntity<Map<String, Object>> handleResponseStatus(ResponseStatusException ex) {
    HttpStatusCode status = ex.getStatusCode();
    Map<String, Object> body = new HashMap<>();
    body.put("timestamp", LocalDateTime.now());
    body.put("status", status.value());
    body.put("error", msg("error.business.title"));
    body.put("message", ex.getReason() != null ? ex.getReason() : msg("error.default.message"));

    return ResponseEntity.status(status).body(body);
  }

  // Trata erros de validação dos DTOs anotados com @Valid
  @ExceptionHandler(MethodArgumentNotValidException.class)
  public ResponseEntity<Map<String, Object>> handleValidation(MethodArgumentNotValidException ex) {
    Map<String, String> campos = new HashMap<>();
    for (FieldError fieldError : ex.getBindingResult().getFieldErrors()) {
      // Mapeia o nome de cada campo inválido à sua respectiva mensagem de erro
      campos.put(fieldError.getField(), fieldError.getDefaultMessage());
    }

    Map<String, Object> body = new HashMap<>();
    body.put("timestamp", LocalDateTime.now());
    body.put("status", HttpStatus.BAD_REQUEST.value());
    body.put("error", msg("error.validation.title"));
    body.put("fields", campos);

    return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(body);
  }

  // Captura qualquer outro erro inesperado e devolve resposta padronizada com HTTP 500
  @ExceptionHandler(Exception.class)
  public ResponseEntity<Map<String, Object>> handleGeneric(Exception ex) {
    Map<String, Object> body = new HashMap<>();
    body.put("timestamp", LocalDateTime.now());
    body.put("status", HttpStatus.INTERNAL_SERVER_ERROR.value());
    body.put("error", msg("error.internal.title"));
    body.put("message", ex.getMessage() != null ? ex.getMessage() : msg("error.default.message"));

    return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(body);
  }
}