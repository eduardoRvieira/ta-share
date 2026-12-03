package com.grupo5.ta_share.service;

import com.grupo5.ta_share.dto.request.UsuarioRequestDTO;
import com.grupo5.ta_share.dto.response.UsuarioResponseDTO;
import com.grupo5.ta_share.model.Usuario;
import com.grupo5.ta_share.repository.UsuarioRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Service
public class UsuarioService {

    @Autowired
    private UsuarioRepository usuarioRepository;

    // Injeta o BCryptPasswordEncoder definido no SecurityConfig
    @Autowired
    private PasswordEncoder passwordEncoder;

    public List<UsuarioResponseDTO> listarTodos() {
        return usuarioRepository.findAll().stream()
                .map(this::toResponseDTO)
                .toList();
    }

    public Optional<UsuarioResponseDTO> buscarPorId(Integer id) {
        return usuarioRepository.findById(id)
                .map(this::toResponseDTO);
    }

    public UsuarioResponseDTO criar(UsuarioRequestDTO dto) {
        Usuario usuario = new Usuario();
        usuario.setNome(dto.nome());
        usuario.setEmail(dto.email());
        // Criptografa a senha com BCrypt antes de salvar no banco (nunca salva texto puro)
        usuario.setSenha(passwordEncoder.encode(dto.senha()));
        usuario.setCpf(dto.cpf());
        usuario.setTelefone(dto.telefone());
        usuario.setPerfil(dto.perfil());
        usuario.setCriadoEms(LocalDateTime.now());

        return toResponseDTO(usuarioRepository.save(usuario));
    }

    public Optional<UsuarioResponseDTO> atualizar(Integer id, UsuarioRequestDTO dto) {
        return usuarioRepository.findById(id).map(existente -> {
            existente.setNome(dto.nome());
            existente.setEmail(dto.email());
            // Só recriptografa se uma nova senha foi enviada e ainda não for um hash BCrypt ($2a$)
            if (dto.senha() != null && !dto.senha().isBlank() && !dto.senha().startsWith("$2a$")) {
                existente.setSenha(passwordEncoder.encode(dto.senha()));
            }
            existente.setCpf(dto.cpf());
            existente.setTelefone(dto.telefone());
            existente.setPerfil(dto.perfil());

            return toResponseDTO(usuarioRepository.save(existente));
        });
    }

    public boolean deletar(Integer id) {
        if (!usuarioRepository.existsById(id)) {
            return false;
        }
        usuarioRepository.deleteById(id);
        return true;
    }

    // Método auxiliar que retorna a entidade completa (usado internamente por outros Services)
    public Usuario buscarEntidadePorId(Integer id) {
        return usuarioRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Usuário não encontrado!"));
    }

    // Converte a entidade para DTO ocultando senha e CPF na resposta da API
    public UsuarioResponseDTO toResponseDTO(Usuario usuario) {
        return new UsuarioResponseDTO(
                usuario.getId(),
                usuario.getNome(),
                usuario.getEmail(),
                usuario.getTelefone(),
                usuario.getPerfil(),
                usuario.getCriadoEms()
        );
    }
}