package com.grupo5.ta_share.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.grupo5.ta_share.dto.request.UsuarioRequestDTO;
import com.grupo5.ta_share.dto.response.UsuarioResponseDTO;
import com.grupo5.ta_share.service.UsuarioService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@AutoConfigureMockMvc(addFilters = false)
@WebMvcTest(UsuarioController.class)
class UsuarioControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private UsuarioService usuarioService;

    @Autowired
    private ObjectMapper objectMapper;

    private UsuarioRequestDTO requestValido;
    private UsuarioResponseDTO responseDTO;

    @BeforeEach
    void setUp() {
        requestValido = new UsuarioRequestDTO(
                "João Silva",
                "joao@email.com",
                "Senha123",
                "111.444.777-35",
                "(47) 99999-9999",
                "Cliente"
        );

        responseDTO = new UsuarioResponseDTO(
                1,
                "João Silva",
                "joao@email.com",
                "(47) 99999-9999",
                "Cliente",
                LocalDateTime.now()
        );
    }

    @Test
    void deveListarTodosOsUsuariosComSucesso() throws Exception {
        when(usuarioService.listarTodos()).thenReturn(List.of(responseDTO));

        mockMvc.perform(get("/api/usuarios"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].id").value(1))
                .andExpect(jsonPath("$[0].nome").value("João Silva"))
                .andExpect(jsonPath("$[0].email").value("joao@email.com"));

        verify(usuarioService, times(1)).listarTodos();
    }

    @Test
    void deveBuscarUsuarioPorIdComSucesso() throws Exception {
        when(usuarioService.buscarPorId(1)).thenReturn(Optional.of(responseDTO));

        mockMvc.perform(get("/api/usuarios/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.nome").value("João Silva"));

        verify(usuarioService, times(1)).buscarPorId(1);
    }

    @Test
    void deveRetornarNotFoundAoBuscarUsuarioInexistente() throws Exception {
        when(usuarioService.buscarPorId(99)).thenReturn(Optional.empty());

        mockMvc.perform(get("/api/usuarios/99"))
                .andExpect(status().isNotFound());

        verify(usuarioService, times(1)).buscarPorId(99);
    }

    @Test
    void deveCriarUsuarioComSucesso() throws Exception {
        when(usuarioService.criar(any(UsuarioRequestDTO.class))).thenReturn(responseDTO);

        mockMvc.perform(post("/api/usuarios")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(requestValido)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.nome").value("João Silva"))
                .andExpect(jsonPath("$.email").value("joao@email.com"));

        verify(usuarioService, times(1)).criar(any(UsuarioRequestDTO.class));
    }

    @Test
    void deveRetornarBadRequestAoCriarUsuarioComDadosInvalidos() throws Exception {
        UsuarioRequestDTO requestInvalido = new UsuarioRequestDTO(
                "   ",              // Viola @NotBlank
                "email-sem-arroba", // Viola @Email
                "",                 // Viola @NotBlank
                "000.000.000-00",   // Viola @CPF
                "",                 // telefone (opcional)
                ""                  // Viola @NotBlank
        );

        mockMvc.perform(post("/api/usuarios")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(requestInvalido)))
                .andExpect(status().isBadRequest());

        verify(usuarioService, never()).criar(any());
    }

    @Test
    void deveAtualizarUsuarioComSucesso() throws Exception {
        when(usuarioService.atualizar(eq(1), any(UsuarioRequestDTO.class)))
                .thenReturn(Optional.of(responseDTO));

        mockMvc.perform(put("/api/usuarios/1")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(requestValido)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.nome").value("João Silva"));

        verify(usuarioService, times(1)).atualizar(eq(1), any(UsuarioRequestDTO.class));
    }

    @Test
    void deveRetornarBadRequestAoAtualizarUsuarioComDadosInvalidos() throws Exception {
        UsuarioRequestDTO requestInvalido = new UsuarioRequestDTO(
                "",
                "invalido",
                "",
                "123.456.789-00",
                null,
                ""
        );

        mockMvc.perform(put("/api/usuarios/1")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(requestInvalido)))
                .andExpect(status().isBadRequest());

        verify(usuarioService, never()).atualizar(any(), any());
    }

    @Test
    void deveRetornarNotFoundAoTentarAtualizarUsuarioInexistente() throws Exception {
        when(usuarioService.atualizar(eq(99), any(UsuarioRequestDTO.class)))
                .thenReturn(Optional.empty());

        mockMvc.perform(put("/api/usuarios/99")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(requestValido)))
                .andExpect(status().isNotFound());

        verify(usuarioService, times(1)).atualizar(eq(99), any(UsuarioRequestDTO.class));
    }

    @Test
    void deveDeletarUsuarioComSucesso() throws Exception {
        when(usuarioService.deletar(1)).thenReturn(true);

        mockMvc.perform(delete("/api/usuarios/1"))
                .andExpect(status().isNoContent());

        verify(usuarioService, times(1)).deletar(1);
    }

    @Test
    void deveRetornarNotFoundAoTentarDeletarUsuarioInexistente() throws Exception {
        when(usuarioService.deletar(99)).thenReturn(false);

        mockMvc.perform(delete("/api/usuarios/99"))
                .andExpect(status().isNotFound());

        verify(usuarioService, times(1)).deletar(99);
    }
}
