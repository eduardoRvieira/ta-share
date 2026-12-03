package com.grupo5.ta_share.controller;

import com.grupo5.ta_share.dto.request.EmprestimoRequestDTO;
import com.grupo5.ta_share.dto.response.EmprestimoResponseDTO;
import com.grupo5.ta_share.service.EmprestimoService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController // Define a classe como controlador REST que retorna dados serializados em JSON
@RequestMapping("/api/emprestimos") // Mapeia todas as requisições deste recurso para /api/emprestimos
public class EmprestimoController {

    @Autowired // Injeta o serviço que contém as regras de negócio de empréstimos
    private EmprestimoService emprestimoService;

    @GetMapping // Retorna todos os empréstimos registrados
    public List<EmprestimoResponseDTO> listar() {
        return emprestimoService.listarTodos();
    }

    @PostMapping // Valida os dados (@Valid) e registra um novo empréstimo
    public ResponseEntity<EmprestimoResponseDTO> criar(@RequestBody @Valid EmprestimoRequestDTO dto) {

        return ResponseEntity.status(HttpStatus.CREATED).body(emprestimoService.criar(dto)); // Retorna 201 Created
    }

    @GetMapping("/{id}") // Consulta um empréstimo específico pelo ID
    public ResponseEntity<EmprestimoResponseDTO> buscarPorId(@PathVariable Integer id) {

        return emprestimoService.buscarPorId(id)
                .map(ResponseEntity::ok) // Retorna 200 OK se encontrar o registro
                .orElse(ResponseEntity.notFound().build()); // Retorna 404 Not Found caso contrário
    }

    @DeleteMapping("/{id}") // Cancela/remove um empréstimo pelo ID
    public ResponseEntity<Void> deletar(@PathVariable Integer id) {

        if (emprestimoService.deletar(id)) {
            return ResponseEntity.noContent().build(); // Retorna 204 No Content após a exclusão
        }

        return ResponseEntity.notFound().build(); // Retorna 404 Not Found se o ID não existir
    }

    @PutMapping("/{id}") // Atualiza o empréstimo (usado também para registrar devolução)
    public ResponseEntity<EmprestimoResponseDTO> atualizar(@PathVariable Integer id, @RequestBody @Valid EmprestimoRequestDTO dto) {
        
        return emprestimoService.atualizar(id, dto)
                .map(ResponseEntity::ok) // Retorna 200 OK com os dados atualizados
                .orElse(ResponseEntity.notFound().build()); // Retorna 404 Not Found se o ID não existir
    }
}