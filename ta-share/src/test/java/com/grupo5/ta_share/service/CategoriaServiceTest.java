package com.grupo5.ta_share.service;

import com.grupo5.ta_share.dto.request.CategoriaRequestDTO;
import com.grupo5.ta_share.dto.response.CategoriaResponseDTO;
import com.grupo5.ta_share.model.Categoria;
import com.grupo5.ta_share.repository.CategoriaRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class CategoriaServiceTest {

    @Mock
    private CategoriaRepository categoriaRepository;

    @InjectMocks
    private CategoriaService categoriaService;

    private Categoria categoria;
    private CategoriaRequestDTO requestDTO;

    @BeforeEach
    void setUp() {
        categoria = new Categoria();
        categoria.setId(1);
        categoria.setNome("Ferramentas");
        categoria.setDescricao("Ferramentas elétricas e manuais");

        requestDTO = new CategoriaRequestDTO(
                "Ferramentas",
                "Ferramentas elétricas e manuais"
        );
    }

    @Test
    void deveListarTodasAsCategorias() {
        when(categoriaRepository.findAll()).thenReturn(List.of(categoria));

        List<CategoriaResponseDTO> resultado = categoriaService.listarTodas();

        assertNotNull(resultado);
        assertEquals(1, resultado.size());
        assertEquals("Ferramentas", resultado.get(0).nome());
        verify(categoriaRepository, times(1)).findAll();
    }

    @Test
    void deveBuscarCategoriaPorIdQuandoExistir() {
        when(categoriaRepository.findById(1)).thenReturn(Optional.of(categoria));

        Optional<CategoriaResponseDTO> resultado = categoriaService.buscarPorId(1);

        assertTrue(resultado.isPresent());
        assertEquals(1, resultado.get().id());
        assertEquals("Ferramentas", resultado.get().nome());
        verify(categoriaRepository, times(1)).findById(1);
    }

    @Test
    void deveRetornarVazioAoBuscarCategoriaInexistente() {
        when(categoriaRepository.findById(99)).thenReturn(Optional.empty());

        Optional<CategoriaResponseDTO> resultado = categoriaService.buscarPorId(99);

        assertTrue(resultado.isEmpty());
        verify(categoriaRepository, times(1)).findById(99);
    }

    @Test
    void deveCriarCategoriaComSucesso() {
        when(categoriaRepository.save(any(Categoria.class))).thenAnswer(inv -> {
            Categoria salva = inv.getArgument(0);
            salva.setId(1);
            return salva;
        });

        CategoriaResponseDTO resultado = categoriaService.criar(requestDTO);

        assertNotNull(resultado);
        assertEquals(1, resultado.id());
        assertEquals("Ferramentas", resultado.nome());
        assertEquals("Ferramentas elétricas e manuais", resultado.descricao());
        verify(categoriaRepository, times(1)).save(any(Categoria.class));
    }

    @Test
    void deveAtualizarCategoriaQuandoIdExistir() {
        CategoriaRequestDTO dtoAtualizado = new CategoriaRequestDTO("Jardinagem", "Equipamentos de jardim");

        when(categoriaRepository.findById(1)).thenReturn(Optional.of(categoria));
        when(categoriaRepository.save(any(Categoria.class))).thenAnswer(inv -> inv.getArgument(0));

        Optional<CategoriaResponseDTO> resultado = categoriaService.atualizar(1, dtoAtualizado);

        assertTrue(resultado.isPresent());
        assertEquals("Jardinagem", resultado.get().nome());
        assertEquals("Equipamentos de jardim", resultado.get().descricao());
        verify(categoriaRepository, times(1)).save(any(Categoria.class));
    }

    @Test
    void deveRetornarVazioAoTentarAtualizarCategoriaInexistente() {
        when(categoriaRepository.findById(99)).thenReturn(Optional.empty());

        Optional<CategoriaResponseDTO> resultado = categoriaService.atualizar(99, requestDTO);

        assertTrue(resultado.isEmpty());
        verify(categoriaRepository, never()).save(any());
    }

    @Test
    void deveDeletarCategoriaQuandoIdExistir() {
        when(categoriaRepository.existsById(1)).thenReturn(true);
        doNothing().when(categoriaRepository).deleteById(1);

        boolean deletado = categoriaService.deletar(1);

        assertTrue(deletado);
        verify(categoriaRepository, times(1)).deleteById(1);
    }

    @Test
    void deveRetornarFalsoAoTentarDeletarCategoriaInexistente() {
        when(categoriaRepository.existsById(99)).thenReturn(false);

        boolean deletado = categoriaService.deletar(99);

        assertFalse(deletado);
        verify(categoriaRepository, never()).deleteById(any());
    }
}
