package com.grupo5.ta_share.dto.response;

// DTO enxuto retornado no login contendo apenas o essencial para montar a sessão no Angular
public record LoginResponseDTO(
        Integer id,
        String nome,
        String email,
        String perfil // Usado no front-end para verificar permissões (ex: ehAdmin)
) {}