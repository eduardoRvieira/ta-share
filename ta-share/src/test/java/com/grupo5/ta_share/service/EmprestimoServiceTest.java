package com.grupo5.ta_share.service;

import com.grupo5.ta_share.dto.request.EmprestimoRequestDTO;
import com.grupo5.ta_share.dto.response.EmprestimoResponseDTO;
import com.grupo5.ta_share.model.Emprestimo;
import com.grupo5.ta_share.model.Equipamento;
import com.grupo5.ta_share.model.Usuario;
import com.grupo5.ta_share.repository.EmprestimoRepository;
import com.grupo5.ta_share.repository.EquipamentoRepository;
import com.grupo5.ta_share.repository.UsuarioRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class EmprestimoServiceTest {

    @Mock
    private EmprestimoRepository emprestimoRepository;

    @Mock
    private EquipamentoRepository equipamentoRepository;

    @Mock
    private UsuarioRepository usuarioRepository;

    @InjectMocks
    private EmprestimoService emprestimoService;

    private Usuario usuario;
    private Equipamento equipamento;
    private Emprestimo emprestimo;
    private EmprestimoRequestDTO requestDTO;

    @BeforeEach
    void setUp() {
        usuario = new Usuario();
        usuario.setId(1);
        usuario.setNome("João Silva");

        equipamento = new Equipamento();
        equipamento.setId(1);
        equipamento.setNome("Furadeira");
        equipamento.setStatusItem("DISPONIVEL");

        emprestimo = new Emprestimo();
        emprestimo.setId(1);
        emprestimo.setUsuario(usuario);
        emprestimo.setEquipamento(equipamento);
        emprestimo.setDataEmprestimo(LocalDate.now());
        emprestimo.setDataDevolucaoPrevista(LocalDate.now().plusDays(7));
        emprestimo.setStatus("ATIVO");
        emprestimo.setObservacoes("Uso na obra");

        requestDTO = new EmprestimoRequestDTO(
                1,
                1,
                LocalDate.now(),
                LocalDate.now().plusDays(7),
                null,
                "ATIVO",
                "Uso na obra"
        );
    }

    @Test
    void deveListarTodosOsEmprestimos() {
        when(emprestimoRepository.findAll()).thenReturn(List.of(emprestimo));

        List<EmprestimoResponseDTO> resultado = emprestimoService.listarTodos();

        assertNotNull(resultado);
        assertEquals(1, resultado.size());
        assertEquals("João Silva", resultado.get(0).usuarioNome());
        verify(emprestimoRepository, times(1)).findAll();
    }

    @Test
    void deveBuscarEmprestimoPorIdQuandoExistir() {
        when(emprestimoRepository.findById(1)).thenReturn(Optional.of(emprestimo));

        Optional<EmprestimoResponseDTO> resultado = emprestimoService.buscarPorId(1);

        assertTrue(resultado.isPresent());
        assertEquals(1, resultado.get().id());
        assertEquals("Furadeira", resultado.get().equipamentoNome());
        verify(emprestimoRepository, times(1)).findById(1);
    }

    @Test
    void deveRetornarVazioAoBuscarEmprestimoInexistente() {
        when(emprestimoRepository.findById(99)).thenReturn(Optional.empty());

        Optional<EmprestimoResponseDTO> resultado = emprestimoService.buscarPorId(99);

        assertTrue(resultado.isEmpty());
    }

    @Test
    void deveCriarEmprestimoEAlterarStatusDoEquipamentoParaEmprestado() {
        when(usuarioRepository.findById(1)).thenReturn(Optional.of(usuario));
        when(equipamentoRepository.findById(1)).thenReturn(Optional.of(equipamento));
        when(emprestimoRepository.save(any(Emprestimo.class))).thenAnswer(inv -> {
            Emprestimo salvo = inv.getArgument(0);
            salvo.setId(1);
            return salvo;
        });

        EmprestimoResponseDTO resultado = emprestimoService.criar(requestDTO);

        assertNotNull(resultado);
        assertEquals(1, resultado.id());
        assertEquals("EMPRESTADO", equipamento.getStatusItem());
        verify(equipamentoRepository, times(1)).save(equipamento);
        verify(emprestimoRepository, times(1)).save(any(Emprestimo.class));
    }

    @Test
    void deveLancarNotFoundQuandoUsuarioNaoExistirAoCriar() {
        when(usuarioRepository.findById(1)).thenReturn(Optional.empty());

        ResponseStatusException ex = assertThrows(ResponseStatusException.class,
                () -> emprestimoService.criar(requestDTO));

        assertEquals(HttpStatus.NOT_FOUND, ex.getStatusCode());
        verify(equipamentoRepository, never()).findById(any());
        verify(emprestimoRepository, never()).save(any());
    }

    @Test
    void deveLancarNotFoundQuandoEquipamentoNaoExistirAoCriar() {
        when(usuarioRepository.findById(1)).thenReturn(Optional.of(usuario));
        when(equipamentoRepository.findById(1)).thenReturn(Optional.empty());

        ResponseStatusException ex = assertThrows(ResponseStatusException.class,
                () -> emprestimoService.criar(requestDTO));

        assertEquals(HttpStatus.NOT_FOUND, ex.getStatusCode());
        verify(emprestimoRepository, never()).save(any());
    }

    @Test
    void deveLancarBadRequestQuandoEquipamentoJaEstiverEmprestado() {
        equipamento.setStatusItem("EMPRESTADO");

        when(usuarioRepository.findById(1)).thenReturn(Optional.of(usuario));
        when(equipamentoRepository.findById(1)).thenReturn(Optional.of(equipamento));

        ResponseStatusException ex = assertThrows(ResponseStatusException.class,
                () -> emprestimoService.criar(requestDTO));

        assertEquals(HttpStatus.BAD_REQUEST, ex.getStatusCode());
        verify(emprestimoRepository, never()).save(any());
    }

    @Test
    void deveLancarBadRequestQuandoEquipamentoEstiverEmManutencao() {
        equipamento.setStatusItem("MANUTENCAO");

        when(usuarioRepository.findById(1)).thenReturn(Optional.of(usuario));
        when(equipamentoRepository.findById(1)).thenReturn(Optional.of(equipamento));

        ResponseStatusException ex = assertThrows(ResponseStatusException.class,
                () -> emprestimoService.criar(requestDTO));

        assertEquals(HttpStatus.BAD_REQUEST, ex.getStatusCode());
        verify(emprestimoRepository, never()).save(any());
    }

    @Test
    void deveLancarBadRequestQuandoEquipamentoTiverOutroStatusIndisponivel() {
        equipamento.setStatusItem("INATIVO");

        when(usuarioRepository.findById(1)).thenReturn(Optional.of(usuario));
        when(equipamentoRepository.findById(1)).thenReturn(Optional.of(equipamento));

        ResponseStatusException ex = assertThrows(ResponseStatusException.class,
                () -> emprestimoService.criar(requestDTO));

        assertEquals(HttpStatus.BAD_REQUEST, ex.getStatusCode());
        verify(emprestimoRepository, never()).save(any());
    }

    @Test
    void deveAtualizarEmprestimoEDevolverEquipamentoQuandoStatusForDevolvido() {
        EmprestimoRequestDTO dtoDevolucao = new EmprestimoRequestDTO(
                1,
                1,
                LocalDate.now(),
                LocalDate.now().plusDays(7),
                null,
                "DEVOLVIDO",
                "Devolvido sem avarias"
        );

        when(emprestimoRepository.findById(1)).thenReturn(Optional.of(emprestimo));
        when(usuarioRepository.findById(1)).thenReturn(Optional.of(usuario));
        when(equipamentoRepository.findById(1)).thenReturn(Optional.of(equipamento));
        when(emprestimoRepository.save(any(Emprestimo.class))).thenAnswer(inv -> inv.getArgument(0));

        Optional<EmprestimoResponseDTO> resultado = emprestimoService.atualizar(1, dtoDevolucao);

        assertTrue(resultado.isPresent());
        assertEquals("DISPONIVEL", equipamento.getStatusItem());
        assertEquals("DEVOLVIDO", resultado.get().status());
        assertNotNull(resultado.get().dataDevolucaoReal());
        verify(equipamentoRepository, times(1)).save(equipamento);
    }

    @Test
    void deveRetornarVazioAoTentarAtualizarEmprestimoInexistente() {
        when(emprestimoRepository.findById(99)).thenReturn(Optional.empty());

        Optional<EmprestimoResponseDTO> resultado = emprestimoService.atualizar(99, requestDTO);

        assertTrue(resultado.isEmpty());
        verify(emprestimoRepository, never()).save(any());
    }

    @Test
    void deveDeletarEmprestimoQuandoIdExistir() {
        when(emprestimoRepository.existsById(1)).thenReturn(true);
        doNothing().when(emprestimoRepository).deleteById(1);

        boolean deletado = emprestimoService.deletar(1);

        assertTrue(deletado);
        verify(emprestimoRepository, times(1)).deleteById(1);
    }

    @Test
    void deveRetornarFalsoAoTentarDeletarEmprestimoInexistente() {
        when(emprestimoRepository.existsById(99)).thenReturn(false);

        boolean deletado = emprestimoService.deletar(99);

        assertFalse(deletado);
        verify(emprestimoRepository, never()).deleteById(any());
    }
}
