package com.grupo5.ta_share.model;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;

// Mapeia esta classe Java como uma entidade JPA ligada à tabela "categorias" do banco
@Entity
@Table(name = "categorias")
public class Categoria {

    // Define a chave primária (PK) com auto-incremento gerado pelo banco de dados
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    // Define coluna obrigatória (NOT NULL) com limite de 100 caracteres
    @NotBlank(message = "O nome é obrigatório")
    @Column(nullable = false, length = 100)
    private String nome;

    // Mapeia a coluna como tipo TEXT no banco para suportar descrições longas
    @Column(columnDefinition = "TEXT")
    private String descricao;

    // Construtor vazio obrigatório exigido pelo JPA/Hibernate para instanciar a entidade
    public Categoria() {}

    public Integer getId() { return id; }
    public void setId(Integer id) { this.id = id; }

    public String getNome() { return nome; }
    public void setNome(String nome) { this.nome = nome; }

    public String getDescricao() { return descricao; }
    public void setDescricao(String descricao) { this.descricao = descricao; }
}