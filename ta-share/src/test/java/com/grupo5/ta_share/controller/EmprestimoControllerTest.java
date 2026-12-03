package com.grupo5.ta_share.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.grupo5.ta_share.dto.request.EmprestimoRequestDTO;
import com.grupo5.ta_share.dto.response.EmprestimoResponseDTO;
import com.grupo5.ta_share.service.EmprestimoService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@AutoConfigureMockMvc(addFilters = false)
@WebMvcTest(EmprestimoController.class)
class EmprestimoControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private EmprestimoService emprestimoService;

    @Autowired
    private ObjectMapper objectMapper;

    private EmprestimoRequestDTO requestValido;
    private EmprestimoResponseDTO responseDTO;

    @BeforeEach
    void setUp() {
        requestValido = new EmprestimoRequestDTO(
                1,
                1,
                LocalDate.now(),
                LocalDate.now().plusDays(7),
                null,
                "Ativo",
                "Uso na obra"
        );

        responseDTO = new EmprestimoResponseDTO(
                1,
                1,
                "João Silva",
                1,
                "Furadeira",
                LocalDate.now(),
                LocalDate.now().plusDays(7),
                null,
                "Ativo",
                "Uso na obra"
        );
    }

    @Test
    void deveListarTodosOsEmprestimosComSucesso() throws Exception {
        when(emprestimoService.listarTodos()).thenReturn(List.of(responseDTO));

        mockMvc.perform(get("/api/emprestimos"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].id").value(1));

        verify(emprestimoService, times(1)).listarTodos();
    }

    @Test
    void deveBuscarEmprestimoPorIdComSucesso() throws Exception {
        when(emprestimoService.buscarPorId(1)).thenReturn(Optional.of(responseDTO));

        mockMvc.perform(get("/api/emprestimos/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1));

        verify(emprestimoService, times(1)).buscarPorId(1);
    }

    @Test
    void deveRetornarNotFoundAoBuscarEmprestimoInexistente() throws Exception {
        when(emprestimoService.buscarPorId(99)).thenReturn(Optional.empty());

        mockMvc.perform(get("/api/emprestimos/99"))
                .andExpect(status().isNotFound());

        verify(emprestimoService, times(1)).buscarPorId(99);
    }

    @Test
    void deveCriarEmprestimoComSucesso() throws Exception {
        when(emprestimoService.criar(any(EmprestimoRequestDTO.class))).thenReturn(responseDTO);

        mockMvc.perform(post("/api/emprestimos")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(requestValido)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(1));

        verify(emprestimoService, times(1)).criar(any(EmprestimoRequestDTO.class));
    }

    @Test
    void deveRetornarBadRequestAoCriarEmprestimoComDadosInvalidos() throws Exception {
        mockMvc.perform(post("/api/emprestimos")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{}"))
                .andExpect(status().isBadRequest());

        verify(emprestimoService, never()).criar(any());
    }

    @Test
    void deveAtualizarEmprestimoComSucesso() throws Exception {
        when(emprestimoService.atualizar(eq(1), any(EmprestimoRequestDTO.class)))
                .thenReturn(Optional.of(responseDTO));

        mockMvc.perform(put("/api/emprestimos/1")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(requestValido)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1));

        verify(emprestimoService, times(1)).atualizar(eq(1), any(EmprestimoRequestDTO.class));
    }

    @Test
    void deveRetornarBadRequestAoAtualizarEmprestimoComDadosInvalidos() throws Exception {
        mockMvc.perform(put("/api/emprestimos/1")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{}"))
                .andExpect(status().isBadRequest());

        verify(emprestimoService, never()).atualizar(any(), any());
    }

    @Test
    void deveRetornarNotFoundAoTentarAtualizarEmprestimoInexistente() throws Exception {
        when(emprestimoService.atualizar(eq(99), any(EmprestimoRequestDTO.class)))
                .thenReturn(Optional.empty());

        mockMvc.perform(put("/api/emprestimos/99")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(requestValido)))
                .andExpect(status().isNotFound());

        verify(emprestimoService, times(1)).atualizar(eq(99), any(EmprestimoRequestDTO.class));
    }

    @Test
    void deveDeletarEmprestimoComSucesso() throws Exception {
        when(emprestimoService.deletar(1)).thenReturn(true);

        mockMvc.perform(delete("/api/emprestimos/1"))
                .andExpect(status().isNoContent());

        verify(emprestimoService, times(1)).deletar(1);
    }

    @Test
    void deveRetornarNotFoundAoTentarDeletarEmprestimoInexistente() throws Exception {
        when(emprestimoService.deletar(99)).thenReturn(false);

        mockMvc.perform(delete("/api/emprestimos/99"))
                .andExpect(status().isNotFound());

        verify(emprestimoService, times(1)).deletar(99);
    }
}
