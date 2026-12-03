package com.grupo5.ta_share.controller;

import com.grupo5.ta_share.dto.request.UsuarioRequestDTO;
import com.grupo5.ta_share.dto.response.UsuarioResponseDTO;
import com.grupo5.ta_share.service.UsuarioService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController // Define a classe como controlador REST para comunicação via JSON
@RequestMapping("/api/usuarios") // Define a rota base /api/usuarios para os endpoints de usuários
public class UsuarioController {

    @Autowired // Injeta o serviço de usuários responsável pela lógica e criptografia de senha
    private UsuarioService usuarioService;

    @GetMapping // Retorna a lista de todos os usuários
    public List<UsuarioResponseDTO> listar() {
        return usuarioService.listarTodos();
    }

    @PostMapping // Valida o DTO (@Valid) e cadastra um novo usuário
    public ResponseEntity<UsuarioResponseDTO> criar(@RequestBody @Valid UsuarioRequestDTO dto) {
        return ResponseEntity.status(HttpStatus.CREATED).body(usuarioService.criar(dto)); // Retorna 201 Created
    }

    @GetMapping("/{id}") // Busca um usuário pelo ID passado na rota
    public ResponseEntity<UsuarioResponseDTO> buscarPorId(@PathVariable Integer id) {

        return usuarioService.buscarPorId(id)
                .map(ResponseEntity::ok) // Retorna 200 OK com os dados do usuário
                .orElse(ResponseEntity.notFound().build()); // Retorna 404 Not Found se não existir
    }

    @DeleteMapping("/{id}") // Exclui um usuário pelo ID
    public ResponseEntity<Void> deletar(@PathVariable Integer id) {

        if (usuarioService.deletar(id)) {
            return ResponseEntity.noContent().build(); // Retorna 204 No Content ao deletar com sucesso
        }

        return ResponseEntity.notFound().build(); // Retorna 404 Not Found se o usuário não existir
    }

    @PutMapping("/{id}") // Atualiza os dados cadastrais de um usuário
    public ResponseEntity<UsuarioResponseDTO> atualizar(@PathVariable Integer id, @RequestBody @Valid UsuarioRequestDTO dto) {
        
        return usuarioService.atualizar(id, dto)
                .map(ResponseEntity::ok) // Retorna 200 OK com o usuário atualizado
                .orElse(ResponseEntity.notFound().build()); // Retorna 404 Not Found se o ID não existir
    }
}