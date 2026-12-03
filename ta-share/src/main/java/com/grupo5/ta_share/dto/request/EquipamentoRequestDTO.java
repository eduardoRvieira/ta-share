package com.grupo5.ta_share.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

// DTO de entrada para cadastro e edição de equipamentos assistivos
public record EquipamentoRequestDTO(
        @NotBlank(message = "O nome é obrigatório") // Exige o nome do equipamento
        String nome,

        @NotBlank(message = "O patrimônio é obrigatório") // Exige o código único de patrimônio
        String patrimonio,

        @NotNull(message = "A categoria é obrigatória") // Exige o ID da categoria vinculada
        Integer categoriaId,

        @NotBlank(message = "O estado de conservação é obrigatório") // Exige o estado (ex: NOVO, BOM)
        String estadoConservacao,

        @NotBlank(message = "Obrigatório o status do item") // Exige disponibilidade (ex: DISPONIVEL, EMPRESTADO)
        String statusItem,

        String descricao // Descrição detalhada opcional
) {}