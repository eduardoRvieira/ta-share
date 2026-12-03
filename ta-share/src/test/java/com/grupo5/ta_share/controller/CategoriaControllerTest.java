package com.grupo5.ta_share.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.grupo5.ta_share.dto.request.CategoriaRequestDTO;
import com.grupo5.ta_share.dto.response.CategoriaResponseDTO;
import com.grupo5.ta_share.service.CategoriaService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.util.List;
import java.util.Optional;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@AutoConfigureMockMvc(addFilters = false)
@WebMvcTest(CategoriaController.class)
class CategoriaControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private CategoriaService categoriaService;

    @Autowired
    private ObjectMapper objectMapper;

    private CategoriaRequestDTO requestValido;
    private CategoriaResponseDTO responseDTO;

    @BeforeEach
    void setUp() {
        // Ajuste os argumentos abaixo se o seu DTO tiver campos diferentes
        requestValido = new CategoriaRequestDTO("Ferramentas", "Ferramentas elétricas e manuais");
        responseDTO = new CategoriaResponseDTO(1, "Ferramentas", "Ferramentas elétricas e manuais");
    }

    @Test
    void deveListarTodasAsCategoriasComSucesso() throws Exception {
        when(categoriaService.listarTodas()).thenReturn(List.of(responseDTO));

        mockMvc.perform(get("/api/categorias"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].id").value(1))
                .andExpect(jsonPath("$[0].nome").value("Ferramentas"));

        verify(categoriaService, times(1)).listarTodas();
    }

    @Test
    void deveBuscarCategoriaPorIdComSucesso() throws Exception {
        when(categoriaService.buscarPorId(1)).thenReturn(Optional.of(responseDTO));

        mockMvc.perform(get("/api/categorias/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.nome").value("Ferramentas"));

        verify(categoriaService, times(1)).buscarPorId(1);
    }

    @Test
    void deveRetornarNotFoundAoBuscarCategoriaInexistente() throws Exception {
        when(categoriaService.buscarPorId(99)).thenReturn(Optional.empty());

        mockMvc.perform(get("/api/categorias/99"))
                .andExpect(status().isNotFound());

        verify(categoriaService, times(1)).buscarPorId(99);
    }

    @Test
    void deveCriarCategoriaComSucesso() throws Exception {
        when(categoriaService.criar(any(CategoriaRequestDTO.class))).thenReturn(responseDTO);

        mockMvc.perform(post("/api/categorias")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(requestValido)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.nome").value("Ferramentas"));

        verify(categoriaService, times(1)).criar(any(CategoriaRequestDTO.class));
    }

    @Test
    void deveRetornarBadRequestAoCriarCategoriaComDadosInvalidos() throws Exception {
        CategoriaRequestDTO requestInvalido = new CategoriaRequestDTO("   ", "Descrição válida");

        mockMvc.perform(post("/api/categorias")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(requestInvalido)))
                .andExpect(status().isBadRequest());

        verify(categoriaService, never()).criar(any());
    }

    @Test
    void deveAtualizarCategoriaComSucesso() throws Exception {
        when(categoriaService.atualizar(eq(1), any(CategoriaRequestDTO.class)))
                .thenReturn(Optional.of(responseDTO));

        mockMvc.perform(put("/api/categorias/1")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(requestValido)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.nome").value("Ferramentas"));

        verify(categoriaService, times(1)).atualizar(eq(1), any(CategoriaRequestDTO.class));
    }

    @Test
    void deveRetornarBadRequestAoAtualizarCategoriaComDadosInvalidos() throws Exception {
        CategoriaRequestDTO requestInvalido = new CategoriaRequestDTO("", "Descrição");

        mockMvc.perform(put("/api/categorias/1")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(requestInvalido)))
                .andExpect(status().isBadRequest());

        verify(categoriaService, never()).atualizar(any(), any());
    }

    @Test
    void deveRetornarNotFoundAoTentarAtualizarCategoriaInexistente() throws Exception {
        when(categoriaService.atualizar(eq(99), any(CategoriaRequestDTO.class)))
                .thenReturn(Optional.empty());

        mockMvc.perform(put("/api/categorias/99")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(requestValido)))
                .andExpect(status().isNotFound());

        verify(categoriaService, times(1)).atualizar(eq(99), any(CategoriaRequestDTO.class));
    }

    @Test
    void deveDeletarCategoriaComSucesso() throws Exception {
        when(categoriaService.deletar(1)).thenReturn(true);

        mockMvc.perform(delete("/api/categorias/1"))
                .andExpect(status().isNoContent());

        verify(categoriaService, times(1)).deletar(1);
    }

    @Test
    void deveRetornarNotFoundAoTentarDeletarCategoriaInexistente() throws Exception {
        when(categoriaService.deletar(99)).thenReturn(false);

        mockMvc.perform(delete("/api/categorias/99"))
                .andExpect(status().isNotFound());

        verify(categoriaService, times(1)).deletar(99);
    }
}
