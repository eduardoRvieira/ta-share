package com.grupo5.ta_share.service;

import com.grupo5.ta_share.dto.request.UsuarioRequestDTO;
import com.grupo5.ta_share.dto.response.UsuarioResponseDTO;
import com.grupo5.ta_share.model.Usuario;
import com.grupo5.ta_share.repository.UsuarioRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.server.ResponseStatusException;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class UsuarioServiceTest {

    @Mock
    private UsuarioRepository usuarioRepository;

    @Mock
    private PasswordEncoder passwordEncoder;

    @InjectMocks
    private UsuarioService usuarioService;

    private Usuario usuario;
    private UsuarioRequestDTO requestDTO;

    @BeforeEach
    void setUp() {
        usuario = new Usuario();
        usuario.setId(1);
        usuario.setNome("Usuário Teste");
        usuario.setEmail("teste@email.com");
        usuario.setSenha("$2a$10$encryptedHashMock");
        usuario.setCpf("111.444.777-35");
        usuario.setTelefone("(47) 99999-9999");
        usuario.setPerfil("Cliente");
        usuario.setCriadoEms(LocalDateTime.now());

        requestDTO = new UsuarioRequestDTO(
                "Usuário Teste",
                "teste@email.com",
                "minhasenha123",
                "111.444.777-35",
                "(47) 99999-9999",
                "Cliente"
        );
    }

    @Test
    void deveListarTodosOsUsuarios() {
        when(usuarioRepository.findAll()).thenReturn(List.of(usuario));

        List<UsuarioResponseDTO> resultado = usuarioService.listarTodos();

        assertNotNull(resultado);
        assertEquals(1, resultado.size());
        assertEquals("Usuário Teste", resultado.get(0).nome());
        verify(usuarioRepository, times(1)).findAll();
    }

    @Test
    void deveBuscarUsuarioPorIdQuandoExistir() {
        when(usuarioRepository.findById(1)).thenReturn(Optional.of(usuario));

        Optional<UsuarioResponseDTO> resultado = usuarioService.buscarPorId(1);

        assertTrue(resultado.isPresent());
        assertEquals(1, resultado.get().id());
        assertEquals("Usuário Teste", resultado.get().nome());
        verify(usuarioRepository, times(1)).findById(1);
    }

    @Test
    void deveRetornarVazioAoBuscarUsuarioInexistente() {
        when(usuarioRepository.findById(99)).thenReturn(Optional.empty());

        Optional<UsuarioResponseDTO> resultado = usuarioService.buscarPorId(99);

        assertTrue(resultado.isEmpty());
        verify(usuarioRepository, times(1)).findById(99);
    }

    @Test
    void deveCriarNovoUsuarioComSenhaCriptografadaEDataCriacao() {
        when(passwordEncoder.encode("minhasenha123")).thenReturn("$2a$10$encryptedHashMock");
        when(usuarioRepository.save(any(Usuario.class))).thenAnswer(inv -> {
            Usuario salvo = inv.getArgument(0);
            salvo.setId(1);
            return salvo;
        });

        UsuarioResponseDTO salvo = usuarioService.criar(requestDTO);

        assertNotNull(salvo);
        assertEquals(1, salvo.id());
        assertEquals("Usuário Teste", salvo.nome());
        assertNotNull(salvo.criadoEms());
        verify(passwordEncoder, times(1)).encode("minhasenha123");
        verify(usuarioRepository, times(1)).save(any(Usuario.class));
    }

    @Test
    void deveAtualizarUsuarioECriptografarNovaSenha() {
        UsuarioRequestDTO dtoAtualizado = new UsuarioRequestDTO(
                "Nome Atualizado",
                "novo@email.com",
                "novaSenha456",
                "111.444.777-35",
                "(47) 98888-8888",
                "Admin"
        );

        when(usuarioRepository.findById(1)).thenReturn(Optional.of(usuario));
        when(passwordEncoder.encode("novaSenha456")).thenReturn("$2a$10$novoHashCriptografado");
        when(usuarioRepository.save(any(Usuario.class))).thenAnswer(inv -> inv.getArgument(0));

        Optional<UsuarioResponseDTO> resultado = usuarioService.atualizar(1, dtoAtualizado);

        assertTrue(resultado.isPresent());
        assertEquals("Nome Atualizado", resultado.get().nome());
        assertEquals("$2a$10$novoHashCriptografado", usuario.getSenha());
        verify(passwordEncoder, times(1)).encode("novaSenha456");
    }

    @Test
    void naoDeveReCriptografarSenhaAoAtualizarSeJaComecarComBcrypt() {
        UsuarioRequestDTO dtoSenhaJaCriptografada = new UsuarioRequestDTO(
                "Nome Atualizado",
                "teste@email.com",
                "$2a$10$alreadyEncryptedHash",
                "111.444.777-35",
                "(47) 99999-9999",
                "Cliente"
        );

        when(usuarioRepository.findById(1)).thenReturn(Optional.of(usuario));
        when(usuarioRepository.save(any(Usuario.class))).thenAnswer(inv -> inv.getArgument(0));

        Optional<UsuarioResponseDTO> resultado = usuarioService.atualizar(1, dtoSenhaJaCriptografada);

        assertTrue(resultado.isPresent());
        verify(passwordEncoder, never()).encode(any());
    }

    @Test
    void deveRetornarVazioAoTentarAtualizarUsuarioInexistente() {
        when(usuarioRepository.findById(99)).thenReturn(Optional.empty());

        Optional<UsuarioResponseDTO> resultado = usuarioService.atualizar(99, requestDTO);

        assertTrue(resultado.isEmpty());
        verify(usuarioRepository, never()).save(any());
    }

    @Test
    void deveBuscarEntidadePorIdQuandoExistir() {
        when(usuarioRepository.findById(1)).thenReturn(Optional.of(usuario));

        Usuario resultado = usuarioService.buscarEntidadePorId(1);

        assertNotNull(resultado);
        assertEquals(1, resultado.getId());
    }

    @Test
    void deveLancarNotFoundAoBuscarEntidadeInexistente() {
        when(usuarioRepository.findById(99)).thenReturn(Optional.empty());

        ResponseStatusException ex = assertThrows(ResponseStatusException.class,
                () -> usuarioService.buscarEntidadePorId(99));

        assertEquals(HttpStatus.NOT_FOUND, ex.getStatusCode());
    }

    @Test
    void deveDeletarUsuarioQuandoIdExistir() {
        when(usuarioRepository.existsById(1)).thenReturn(true);
        doNothing().when(usuarioRepository).deleteById(1);

        boolean deletado = usuarioService.deletar(1);

        assertTrue(deletado);
        verify(usuarioRepository, times(1)).deleteById(1);
    }

    @Test
    void deveRetornarFalsoAoTentarDeletarUsuarioInexistente() {
        when(usuarioRepository.existsById(99)).thenReturn(false);

        boolean deletado = usuarioService.deletar(99);

        assertFalse(deletado);
        verify(usuarioRepository, never()).deleteById(any());
    }
}
