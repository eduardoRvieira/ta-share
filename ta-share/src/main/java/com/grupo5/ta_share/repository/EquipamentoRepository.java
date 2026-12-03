package com.grupo5.ta_share.repository;

import com.grupo5.ta_share.model.Equipamento;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

// Marca a interface como camada de persistência para a entidade Equipamento
@Repository
// Fornece operações de banco de dados prontas em tempo de execução sem precisar escrever SQL
public interface EquipamentoRepository extends JpaRepository<Equipamento, Integer> {
}