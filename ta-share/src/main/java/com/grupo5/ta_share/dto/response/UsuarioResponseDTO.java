package com.grupo5.ta_share.dto.response;

import java.time.LocalDateTime;

// DTO de saída que omite propositalmente senha e CPF para proteger dados sensíveis na API
public record UsuarioResponseDTO(
        Integer id,
        String nome,
        String email,
        String telefone,
        String perfil,
        LocalDateTime criadoEms // Data/hora de criação do cadastro no banco
) {}