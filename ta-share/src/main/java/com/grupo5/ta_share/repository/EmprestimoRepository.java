package com.grupo5.ta_share.repository;

import com.grupo5.ta_share.model.Emprestimo;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

// Registra o repositório no container do Spring para ser injetado nos Services
@Repository
// Estende JpaRepository informando a Entidade (Emprestimo) e o tipo da chave primária (Integer)
public interface EmprestimoRepository extends JpaRepository<Emprestimo, Integer> {
}