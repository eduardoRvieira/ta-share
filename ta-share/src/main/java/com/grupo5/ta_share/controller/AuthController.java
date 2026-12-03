package com.grupo5.ta_share.controller;

import com.grupo5.ta_share.dto.response.LoginResponseDTO;
import com.grupo5.ta_share.model.Usuario;
import com.grupo5.ta_share.repository.UsuarioRepository;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import java.util.Map;

@RestController // Define a classe como um controlador REST que retorna dados em JSON
@RequestMapping("/api/auth") // Define a URL base para os endpoints de autenticação

public class AuthController {

    private final UsuarioRepository usuarioRepository;
    private final PasswordEncoder passwordEncoder;

    // Injeção de dependências via construtor (prática recomendada no Spring)
    public AuthController(UsuarioRepository usuarioRepository, PasswordEncoder passwordEncoder) {
        this.usuarioRepository = usuarioRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @PostMapping("/login") // Responde a requisições POST em /api/auth/login
    public ResponseEntity<LoginResponseDTO> login(@RequestBody Map<String, String> body) {
        
        String email = body.get("email");
        String senha = body.get("senha");

        // Retorna erro 400 (Bad Request) se e-mail ou senha vierem vazios
        if (email == null || email.isBlank() || senha == null || senha.isBlank()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "E-mail e senha são obrigatórios.");
        }

        // Busca o usuário pelo e-mail ou lança erro 401 (Unauthorized) se não encontrar
        Usuario usuario = usuarioRepository.findByEmail(email.trim())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.UNAUTHORIZED, "E-mail ou senha inválidos."));

        // Compara a senha digitada com o hash BCrypt salvo no banco de dados
        if (!passwordEncoder.matches(senha, usuario.getSenha())) {
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "E-mail ou senha inválidos.");
        }

        // Retorna status 200 (OK) com os dados básicos da sessão (sem expor a senha)
        return ResponseEntity.ok(new LoginResponseDTO(
                usuario.getId(),
                usuario.getNome(),
                usuario.getEmail(),
                usuario.getPerfil()
        ));
    }
}