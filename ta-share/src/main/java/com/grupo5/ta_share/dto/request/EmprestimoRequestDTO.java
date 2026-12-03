package com.grupo5.ta_share.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.time.LocalDate;

// DTO que recebe os dados enviados pelo Angular ao criar ou atualizar um empréstimo
public record EmprestimoRequestDTO(
        @NotNull(message = "O usuario é obrigatório") // Garante que o ID do usuário não venha nulo
        Integer usuarioId,

        @NotNull(message = "O equipamento é obrigatório") // Garante que o ID do equipamento não venha nulo
        Integer equipamentoId,

        LocalDate dataEmprestimo, // Opcional: se vier nulo, o Service assume a data atual

        @NotNull(message = "Data obrigatória") // Exige a data prevista para devolução
        LocalDate dataDevolucaoPrevista,

        LocalDate dataDevolucaoReal, // Preenchida apenas quando o equipamento é devolvido

        @NotBlank(message = "O status é obrigatório") // Exige status válido (ex: ATIVO, DEVOLVIDO)
        String status,

        String observacoes // Campo opcional para anotações extras
) {}