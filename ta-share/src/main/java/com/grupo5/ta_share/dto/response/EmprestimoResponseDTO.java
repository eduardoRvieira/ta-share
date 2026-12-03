package com.grupo5.ta_share.dto.response;

import java.time.LocalDate;

// DTO de saída que já inclui os nomes do usuário e do equipamento para facilitar a exibição na tabela
public record EmprestimoResponseDTO(
        Integer id,
        Integer usuarioId,
        String usuarioNome, // Evita que o front-end precise fazer outra requisição para descobrir o nome do usuário
        Integer equipamentoId,
        String equipamentoNome, // Evita que o front-end precise cruzar o ID para exibir o nome do equipamento
        LocalDate dataEmprestimo,
        LocalDate dataDevolucaoPrevista,
        LocalDate dataDevolucaoReal,
        String status,
        String observacoes
) {}