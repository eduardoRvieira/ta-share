package com.grupo5.ta_share.service;

import com.grupo5.ta_share.dto.request.CategoriaRequestDTO;
import com.grupo5.ta_share.dto.response.CategoriaResponseDTO;
import com.grupo5.ta_share.model.Categoria;
import com.grupo5.ta_share.repository.CategoriaRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

// Marca a classe como camada de regras de negócio gerenciada pelo Spring
@Service
public class CategoriaService {

    // Injeta o repositório para acessar a tabela categorias no banco
    @Autowired
    private CategoriaRepository categoriaRepository;

    // Busca todas as entidades e converte cada uma para DTO de resposta usando Stream
    public List<CategoriaResponseDTO> listarTodas() {
        return categoriaRepository.findAll().stream()
                .map(this::toResponseDTO)
                .toList();
    }

    public Optional<CategoriaResponseDTO> buscarPorId(Integer id) {
        return categoriaRepository.findById(id)
                .map(this::toResponseDTO);
    }

    // Converte o DTO de entrada em Entidade, salva no banco e devolve o DTO de saída
    public CategoriaResponseDTO criar(CategoriaRequestDTO dto) {
        Categoria categoria = new Categoria();
        categoria.setNome(dto.nome());
        categoria.setDescricao(dto.descricao());

        return toResponseDTO(categoriaRepository.save(categoria));
    }

    // Busca a categoria pelo ID; se existir, atualiza os campos e salva no banco
    public Optional<CategoriaResponseDTO> atualizar(Integer id, CategoriaRequestDTO dto) {
        return categoriaRepository.findById(id).map(existente -> {
            existente.setNome(dto.nome());
            existente.setDescricao(dto.descricao());

            return toResponseDTO(categoriaRepository.save(existente));
        });
    }

    // Verifica se o ID existe antes de excluir; retorna false se não encontrar
    public boolean deletar(Integer id) {
        if (!categoriaRepository.existsById(id)) {
            return false;
        }
        categoriaRepository.deleteById(id);
        return true;
    }

    // Método auxiliar que converte a Entidade do banco para o DTO enviado ao front-end
    public CategoriaResponseDTO toResponseDTO(Categoria categoria) {
        return new CategoriaResponseDTO(
                categoria.getId(),
                categoria.getNome(),
                categoria.getDescricao()
        );
    }
}