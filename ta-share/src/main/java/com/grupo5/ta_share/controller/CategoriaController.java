package com.grupo5.ta_share.controller;

import com.grupo5.ta_share.dto.request.CategoriaRequestDTO;
import com.grupo5.ta_share.dto.response.CategoriaResponseDTO;
import com.grupo5.ta_share.service.CategoriaService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController // Define a classe como controlador REST que retorna respostas em JSON
@RequestMapping("/api/categorias") // Define o prefixo de URL para todos os endpoints de categorias

public class CategoriaController {

    @Autowired // Injeta o serviço responsável pelas regras de negócio de categorias
    private CategoriaService categoriaService;

    @GetMapping // Lista todas as categorias cadastradas
    public List<CategoriaResponseDTO> listar() {
        return categoriaService.listarTodas();
    }

    @PostMapping // Valida o JSON recebido (@Valid) e cria uma nova categoria
    public ResponseEntity<CategoriaResponseDTO> criar(@RequestBody @Valid CategoriaRequestDTO dto) {
        return ResponseEntity.status(HttpStatus.CREATED).body(categoriaService.criar(dto)); // Retorna 201 Created
    }

    @GetMapping("/{id}") // Busca uma categoria específica pelo ID da URL
    public ResponseEntity<CategoriaResponseDTO> buscarPorId(@PathVariable Integer id) {

        return categoriaService.buscarPorId(id)
                .map(ResponseEntity::ok) // Retorna 200 OK se a categoria existir
                .orElse(ResponseEntity.notFound().build()); // Retorna 404 Not Found se não existir
    }

    @DeleteMapping("/{id}") // Remove uma categoria pelo ID
    public ResponseEntity<Void> deletar(@PathVariable Integer id) {
        
        if (categoriaService.deletar(id)) {
            return ResponseEntity.noContent().build(); // Retorna 204 No Content ao excluir com sucesso
        }

        return ResponseEntity.notFound().build(); // Retorna 404 Not Found se o ID não for encontrado
    }

    @PutMapping("/{id}") // Atualiza os dados de uma categoria existente
    public ResponseEntity<CategoriaResponseDTO> atualizar(@PathVariable Integer id, @RequestBody @Valid CategoriaRequestDTO dto) {
        
        return categoriaService.atualizar(id, dto)

                .map(ResponseEntity::ok) // Retorna 200 OK com a categoria atualizada
                .orElse(ResponseEntity.notFound().build()); // Retorna 404 Not Found se o ID não existir
    }
}   