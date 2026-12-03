package com.grupo5.ta_share.dto.response;

import java.time.LocalDateTime;

// DTO de saída com os dados completos do equipamento e o nome da sua categoria
public record EquipamentoResponseDTO(
        Integer id,
        String nome,
        String patrimonio,
        Integer categoriaId,
        String categoriaNome, // Campo achatado (flattened) vindo do relacionamento com Categoria
        String estadoConservacao,
        String statusItem,
        String descricao,
        LocalDateTime criadoEm // Data e hora exatas em que o registro foi salvo no banco
) {}