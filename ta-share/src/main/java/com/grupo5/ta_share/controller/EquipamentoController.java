package com.grupo5.ta_share.controller;

import com.grupo5.ta_share.dto.request.EquipamentoRequestDTO;
import com.grupo5.ta_share.dto.response.EquipamentoResponseDTO;
import com.grupo5.ta_share.service.EquipamentoService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController // Indica que os retornos dos métodos serão serializados diretamente em JSON
@RequestMapping("/api/equipamentos") // Mapeia todas as requisições deste recurso para /api/equipamentos
public class EquipamentoController {

    @Autowired // Injeta automaticamente a camada de regras de negócio (Service)
    private EquipamentoService equipamentoService;

    @GetMapping // Retorna a lista completa
    public List<EquipamentoResponseDTO> listar() {
        return equipamentoService.listarTodos();
    }

    @PostMapping // @Valid aciona as validações do DTO antes de entrar no método
    public ResponseEntity<EquipamentoResponseDTO> criar(@RequestBody @Valid EquipamentoRequestDTO dto) {
        
        // Retorna status 201 (CREATED) junto com o registro recém-criado
        return ResponseEntity.status(HttpStatus.CREATED).body(equipamentoService.criar(dto));
    }

    @GetMapping("/{id}") // @PathVariable extrai o ID dinâmico da URL
    public ResponseEntity<EquipamentoResponseDTO> buscarPorId(@PathVariable Integer id) {

        // Retorna 200 (OK) se encontrar o Optional, ou 404 (Not Found) se não existir
        return equipamentoService.buscarPorId(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deletar(@PathVariable Integer id) {

        if (equipamentoService.deletar(id)) {
            return ResponseEntity.noContent().build(); // Retorna 204 (No Content) quando exclui com sucesso
        }

        return ResponseEntity.notFound().build(); // Retorna 404 (Not Found) se o ID não existir
    }

    @PutMapping("/{id}") // Atualiza um registro existente
    public ResponseEntity<EquipamentoResponseDTO> atualizar(@PathVariable Integer id, @RequestBody @Valid EquipamentoRequestDTO dto) {
        
        return equipamentoService.atualizar(id, dto)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }
}