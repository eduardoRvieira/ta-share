package com.grupo5.ta_share.service;

import com.grupo5.ta_share.dto.request.EquipamentoRequestDTO;
import com.grupo5.ta_share.dto.response.EquipamentoResponseDTO;
import com.grupo5.ta_share.model.Categoria;
import com.grupo5.ta_share.model.Equipamento;
import com.grupo5.ta_share.repository.CategoriaRepository;
import com.grupo5.ta_share.repository.EquipamentoRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class EquipamentoServiceTest {

    @Mock
    private EquipamentoRepository equipamentoRepository;

    @Mock
    private CategoriaRepository categoriaRepository;

    @InjectMocks
    private EquipamentoService equipamentoService;

    private Categoria categoria;
    private Equipamento equipamento;
    private EquipamentoRequestDTO requestDTO;

    @BeforeEach
    void setUp() {
        categoria = new Categoria();
        categoria.setId(1);
        categoria.setNome("Ferramentas");

        equipamento = new Equipamento();
        equipamento.setId(1);
        equipamento.setNome("Furadeira");
        equipamento.setPatrimonio("PAT-001");
        equipamento.setCategoria(categoria);
        equipamento.setEstadoConservacao("Novo");
        equipamento.setStatusItem("DISPONIVEL");
        equipamento.setDescricao("Furadeira de impacto");
        equipamento.setCriadoEm(LocalDateTime.now());

        requestDTO = new EquipamentoRequestDTO(
                "Furadeira",
                "PAT-001",
                1,
                "Novo",
                "DISPONIVEL",
                "Furadeira de impacto"
        );
    }

    @Test
    void deveListarTodosOsEquipamentos() {
        when(equipamentoRepository.findAll()).thenReturn(List.of(equipamento));

        List<EquipamentoResponseDTO> resultado = equipamentoService.listarTodos();

        assertNotNull(resultado);
        assertEquals(1, resultado.size());
        assertEquals("Furadeira", resultado.get(0).nome());
        verify(equipamentoRepository, times(1)).findAll();
    }

    @Test
    void deveBuscarEquipamentoPorIdQuandoExistir() {
        when(equipamentoRepository.findById(1)).thenReturn(Optional.of(equipamento));

        Optional<EquipamentoResponseDTO> resultado = equipamentoService.buscarPorId(1);

        assertTrue(resultado.isPresent());
        assertEquals(1, resultado.get().id());
        assertEquals("Furadeira", resultado.get().nome());
        verify(equipamentoRepository, times(1)).findById(1);
    }

    @Test
    void deveRetornarVazioAoBuscarEquipamentoInexistente() {
        when(equipamentoRepository.findById(99)).thenReturn(Optional.empty());

        Optional<EquipamentoResponseDTO> resultado = equipamentoService.buscarPorId(99);

        assertTrue(resultado.isEmpty());
        verify(equipamentoRepository, times(1)).findById(99);
    }

    @Test
    void deveCriarEquipamentoComSucesso() {
        when(categoriaRepository.findById(1)).thenReturn(Optional.of(categoria));
        when(equipamentoRepository.save(any(Equipamento.class))).thenAnswer(inv -> {
            Equipamento salvo = inv.getArgument(0);
            salvo.setId(1);
            return salvo;
        });

        EquipamentoResponseDTO resultado = equipamentoService.criar(requestDTO);

        assertNotNull(resultado);
        assertEquals(1, resultado.id());
        assertEquals("Furadeira", resultado.nome());
        assertEquals("Ferramentas", resultado.categoriaNome());
        assertNotNull(resultado.criadoEm());
        verify(categoriaRepository, times(1)).findById(1);
        verify(equipamentoRepository, times(1)).save(any(Equipamento.class));
    }

    @Test
    void deveLancarNotFoundQuandoCategoriaNaoExistirAoCriar() {
        when(categoriaRepository.findById(1)).thenReturn(Optional.empty());

        ResponseStatusException ex = assertThrows(ResponseStatusException.class,
                () -> equipamentoService.criar(requestDTO));

        assertEquals(HttpStatus.NOT_FOUND, ex.getStatusCode());
        verify(equipamentoRepository, never()).save(any());
    }

    @Test
    void deveAtualizarEquipamentoComSucesso() {
        EquipamentoRequestDTO dtoAtualizado = new EquipamentoRequestDTO(
                "Serra Circular",
                "PAT-002",
                1,
                "Bom",
                "EMPRESTADO",
                "Serra 1400W"
        );

        when(equipamentoRepository.findById(1)).thenReturn(Optional.of(equipamento));
        when(categoriaRepository.findById(1)).thenReturn(Optional.of(categoria));
        when(equipamentoRepository.save(any(Equipamento.class))).thenAnswer(inv -> inv.getArgument(0));

        Optional<EquipamentoResponseDTO> resultado = equipamentoService.atualizar(1, dtoAtualizado);

        assertTrue(resultado.isPresent());
        assertEquals("Serra Circular", resultado.get().nome());
        assertEquals("PAT-002", resultado.get().patrimonio());
        assertEquals("EMPRESTADO", resultado.get().statusItem());
        verify(equipamentoRepository, times(1)).save(any(Equipamento.class));
    }

    @Test
    void deveLancarNotFoundQuandoCategoriaNaoExistirAoAtualizar() {
        when(equipamentoRepository.findById(1)).thenReturn(Optional.of(equipamento));
        when(categoriaRepository.findById(1)).thenReturn(Optional.empty());

        ResponseStatusException ex = assertThrows(ResponseStatusException.class,
                () -> equipamentoService.atualizar(1, requestDTO));

        assertEquals(HttpStatus.NOT_FOUND, ex.getStatusCode());
        verify(equipamentoRepository, never()).save(any());
    }

    @Test
    void deveRetornarVazioAoTentarAtualizarEquipamentoInexistente() {
        when(equipamentoRepository.findById(99)).thenReturn(Optional.empty());

        Optional<EquipamentoResponseDTO> resultado = equipamentoService.atualizar(99, requestDTO);

        assertTrue(resultado.isEmpty());
        verify(categoriaRepository, never()).findById(any());
        verify(equipamentoRepository, never()).save(any());
    }

    @Test
    void deveDeletarEquipamentoQuandoIdExistir() {
        when(equipamentoRepository.existsById(1)).thenReturn(true);
        doNothing().when(equipamentoRepository).deleteById(1);

        boolean deletado = equipamentoService.deletar(1);

        assertTrue(deletado);
        verify(equipamentoRepository, times(1)).deleteById(1);
    }

    @Test
    void deveRetornarFalsoAoTentarDeletarEquipamentoInexistente() {
        when(equipamentoRepository.existsById(99)).thenReturn(false);

        boolean deletado = equipamentoService.deletar(99);

        assertFalse(deletado);
        verify(equipamentoRepository, never()).deleteById(any());
    }
}
