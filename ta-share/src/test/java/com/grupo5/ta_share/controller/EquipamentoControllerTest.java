package com.grupo5.ta_share.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.grupo5.ta_share.dto.request.EquipamentoRequestDTO;
import com.grupo5.ta_share.dto.response.EquipamentoResponseDTO;
import com.grupo5.ta_share.service.EquipamentoService;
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
@WebMvcTest(EquipamentoController.class)
class EquipamentoControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private EquipamentoService equipamentoService;

    @Autowired
    private ObjectMapper objectMapper;

    private EquipamentoRequestDTO requestValido;
    private EquipamentoResponseDTO responseDTO;

    @BeforeEach
    void setUp() {
        requestValido = new EquipamentoRequestDTO(
                "Furadeira",
                "PAT-001",
                1,
                "Novo",
                "Disponível",
                "Furadeira de impacto 750W"
        );

        responseDTO = new EquipamentoResponseDTO(
                1,
                "Furadeira",
                "PAT-001",
                1,
                "Ferramentas",
                "Novo",
                "Disponível",
                "Furadeira de impacto 750W",
                LocalDateTime.now()
        );
    }

    @Test
    void deveListarTodosOsEquipamentosComSucesso() throws Exception {
        when(equipamentoService.listarTodos()).thenReturn(List.of(responseDTO));

        mockMvc.perform(get("/api/equipamentos"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].id").value(1))
                .andExpect(jsonPath("$[0].nome").value("Furadeira"))
                .andExpect(jsonPath("$[0].patrimonio").value("PAT-001"));

        verify(equipamentoService, times(1)).listarTodos();
    }

    @Test
    void deveBuscarEquipamentoPorIdComSucesso() throws Exception {
        when(equipamentoService.buscarPorId(1)).thenReturn(Optional.of(responseDTO));

        mockMvc.perform(get("/api/equipamentos/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.nome").value("Furadeira"));

        verify(equipamentoService, times(1)).buscarPorId(1);
    }

    @Test
    void deveRetornarNotFoundAoBuscarEquipamentoInexistente() throws Exception {
        when(equipamentoService.buscarPorId(99)).thenReturn(Optional.empty());

        mockMvc.perform(get("/api/equipamentos/99"))
                .andExpect(status().isNotFound());

        verify(equipamentoService, times(1)).buscarPorId(99);
    }

    @Test
    void deveCriarEquipamentoComSucesso() throws Exception {
        when(equipamentoService.criar(any(EquipamentoRequestDTO.class))).thenReturn(responseDTO);

        mockMvc.perform(post("/api/equipamentos")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(requestValido)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.nome").value("Furadeira"));

        verify(equipamentoService, times(1)).criar(any(EquipamentoRequestDTO.class));
    }

    @Test
    void deveRetornarBadRequestAoCriarEquipamentoComDadosInvalidos() throws Exception {
        EquipamentoRequestDTO requestInvalido = new EquipamentoRequestDTO(
                "   ", // Viola @NotBlank
                "",    // Viola @NotBlank
                null,  // Viola @NotNull
                "",
                "",
                "Descrição"
        );

        mockMvc.perform(post("/api/equipamentos")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(requestInvalido)))
                .andExpect(status().isBadRequest());

        verify(equipamentoService, never()).criar(any());
    }

    @Test
    void deveAtualizarEquipamentoComSucesso() throws Exception {
        when(equipamentoService.atualizar(eq(1), any(EquipamentoRequestDTO.class)))
                .thenReturn(Optional.of(responseDTO));

        mockMvc.perform(put("/api/equipamentos/1")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(requestValido)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.nome").value("Furadeira"));

        verify(equipamentoService, times(1)).atualizar(eq(1), any(EquipamentoRequestDTO.class));
    }

    @Test
    void deveRetornarBadRequestAoAtualizarEquipamentoComDadosInvalidos() throws Exception {
        EquipamentoRequestDTO requestInvalido = new EquipamentoRequestDTO(
                "",
                "",
                null,
                "",
                "",
                "Descrição"
        );

        mockMvc.perform(put("/api/equipamentos/1")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(requestInvalido)))
                .andExpect(status().isBadRequest());

        verify(equipamentoService, never()).atualizar(any(), any());
    }

    @Test
    void deveRetornarNotFoundAoTentarAtualizarEquipamentoInexistente() throws Exception {
        when(equipamentoService.atualizar(eq(99), any(EquipamentoRequestDTO.class)))
                .thenReturn(Optional.empty());

        mockMvc.perform(put("/api/equipamentos/99")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(requestValido)))
                .andExpect(status().isNotFound());

        verify(equipamentoService, times(1)).atualizar(eq(99), any(EquipamentoRequestDTO.class));
    }

    @Test
    void deveDeletarEquipamentoComSucesso() throws Exception {
        when(equipamentoService.deletar(1)).thenReturn(true);

        mockMvc.perform(delete("/api/equipamentos/1"))
                .andExpect(status().isNoContent());

        verify(equipamentoService, times(1)).deletar(1);
    }

    @Test
    void deveRetornarNotFoundAoTentarDeletarEquipamentoInexistente() throws Exception {
        when(equipamentoService.deletar(99)).thenReturn(false);

        mockMvc.perform(delete("/api/equipamentos/99"))
                .andExpect(status().isNotFound());

        verify(equipamentoService, times(1)).deletar(99);
    }
}
