package com.grupo5.ta_share.dto.request;

import jakarta.validation.constraints.NotBlank;

// record cria uma classe imutável e enxuta ideal para transportar dados (DTO)
public record CategoriaRequestDTO(
        @NotBlank(message = "O nome é obrigatório") // Impede texto nulo, vazio ou só com espaços
        String nome,
        String descricao // Campo opcional (não possui anotação de obrigatoriedade)
) {}