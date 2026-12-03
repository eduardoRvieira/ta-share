package com.grupo5.ta_share.repository;

import com.grupo5.ta_share.model.Usuario;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

// Marca a interface como repositório JPA da entidade Usuario
@Repository
// Além do CRUD padrão, permite criar consultas personalizadas pelo nome do método (Query Methods)
public interface UsuarioRepository extends JpaRepository<Usuario, Integer> {

    // Método de busca por e-mail usado pelo Spring Security (UserDetailsServiceImpl)
    // O Spring Data gera automaticamente "SELECT * FROM usuarios WHERE email = ?" e retorna Optional para evitar NullPointerException
    Optional<Usuario> findByEmail(String email);

}