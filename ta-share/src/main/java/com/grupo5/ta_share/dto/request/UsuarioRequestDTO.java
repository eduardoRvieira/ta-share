package com.grupo5.ta_share.dto.request;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import org.hibernate.validator.constraints.br.CPF;

// DTO de entrada para cadastro e edição de usuários
public record UsuarioRequestDTO(
        @NotBlank(message = "Nome é obrigatório") // Garante que o nome seja preenchido
        String nome,

        @NotBlank(message = "E-mail é obrigatório") // Impede e-mail vazio
        @Email(message = "E-mail inválido") // Valida o formato padrão de e-mail (usuario@dominio)
        String email,

        @NotBlank(message = "Senha obrigatória") // Garante que uma senha seja enviada
        String senha,

        @NotBlank(message = "CPF é obrigatório") // Impede CPF vazio
        @CPF(message = "CPF inválido") // Valida automaticamente os dígitos verificadores do CPF brasileiro
        String cpf,

        String telefone, // Telefone opcional

        @NotBlank(message = "Perfil é obrigatório") // Exige o papel do usuário (ADMIN, PROFISSIONAL, BENEFICIARIO)
        String perfil
) {}