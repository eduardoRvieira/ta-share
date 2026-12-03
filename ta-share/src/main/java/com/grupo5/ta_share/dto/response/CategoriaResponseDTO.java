package com.grupo5.ta_share.dto.response;

// record imutável devolvido pela API em formato JSON com os dados da categoria
public record CategoriaResponseDTO(
        Integer id, // ID gerado pelo banco de dados
        String nome,
        String descricao
) {}