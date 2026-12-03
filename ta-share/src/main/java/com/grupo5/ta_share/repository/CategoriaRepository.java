package com.grupo5.ta_share.repository;

import com.grupo5.ta_share.model.Categoria;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

// Indica ao Spring que esta interface é um componente de acesso a dados (DAO)
@Repository
// Herda automaticamente do Spring Data JPA todos os métodos prontos de CRUD (save, findAll, findById, deleteById)
public interface CategoriaRepository extends JpaRepository<Categoria, Integer> {
}