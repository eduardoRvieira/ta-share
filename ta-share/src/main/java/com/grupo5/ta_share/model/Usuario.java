package com.grupo5.ta_share.model;


import jakarta.persistence.*;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import org.hibernate.validator.constraints.br.CPF;

import java.time.LocalDateTime;

// Mapeia esta entidade para a tabela "usuarios"
@Entity
@Table(name = "usuarios")
public class Usuario {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    @NotBlank(message = "Nome é obrigatório")
    @Column(nullable = false, length = 150)
    private String nome;

    // unique = true garante no banco que cada usuário tenha um e-mail exclusivo
    @NotBlank(message = "E-mail é obrigatório")
    @Email(message = "E-mail inválido")
    @Column(nullable = false, unique = true, length = 150)
    private String email;

    // Armazena o hash criptografado gerado pelo BCryptPasswordEncoder
    @NotBlank(message = "Senha obrigatória")
    @Column(nullable = false)
    private String senha;

    // Valida os dígitos do CPF e garante unicidade (unique = true) na tabela
    @CPF(message = "CPF inválido")
    @NotBlank(message = "CPF é obrigatório")
    @Column(nullable = false, unique = true, length = 14)
    private String cpf;

    @Column(length = 20)
    private String telefone;

    // Guarda o papel de acesso do usuário (ADMIN, PROFISSIONAL ou BENEFICIARIO)
    @NotBlank(message = "Perfil é obrigatório")
    @Column(nullable = false, length = 50)
    private String perfil;

    // Mapeia o atributo criadoEms para a coluna "criado_em" do banco
    @Column(name = "criado_em")
    private LocalDateTime criadoEms;

    public Usuario() {}

    public Integer getId() { return id; }
    public void setId(Integer id) { this.id = id; }

    public String getNome() { return nome; }
    public void setNome(String nome) { this.nome = nome; }

    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }

    public String getSenha() { return senha; }
    public void setSenha(String senha) { this.senha = senha; }

    public String getCpf() { return cpf; }
    public void setCpf(String cpf) { this.cpf = cpf; }

    public String getTelefone() { return telefone; }
    public void setTelefone(String telefone) { this.telefone = telefone; }

    public String getPerfil() { return perfil; }
    public void setPerfil(String perfil) { this.perfil = perfil; }

    public LocalDateTime getCriadoEms() { return criadoEms; }
    public void setCriadoEms(LocalDateTime criadoEms) { this.criadoEms = criadoEms; }
}