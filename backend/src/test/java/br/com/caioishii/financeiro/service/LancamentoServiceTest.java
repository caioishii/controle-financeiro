package br.com.caioishii.financeiro.service;

import br.com.caioishii.financeiro.dto.LancamentoRequest;
import br.com.caioishii.financeiro.entity.Categoria;
import br.com.caioishii.financeiro.entity.Lancamento;
import br.com.caioishii.financeiro.entity.TipoLancamento;
import br.com.caioishii.financeiro.entity.Usuario;
import br.com.caioishii.financeiro.repository.LancamentoRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.YearMonth;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class LancamentoServiceTest {

    @Mock
    private LancamentoRepository lancamentoRepository;

    @Mock
    private CategoriaService categoriaService;

    @InjectMocks
    private LancamentoService lancamentoService;

    private final Usuario usuario = new Usuario();

    private LancamentoRequest dados(String valor, Long categoriaId) {
        return new LancamentoRequest(new BigDecimal(valor), TipoLancamento.DESPESA,
                LocalDate.of(2026, 12, 10), "  Compras  ", categoriaId);
    }

    @Test
    void criaLancamentoComValorEmDuasCasasEDescricaoSemEspacos() {
        Categoria mercado = new Categoria("Mercado", usuario);
        when(categoriaService.buscar(usuario, 1L)).thenReturn(mercado);
        when(lancamentoRepository.save(any(Lancamento.class))).thenAnswer(invocacao -> invocacao.getArgument(0));

        Lancamento salvo = lancamentoService.criar(usuario, dados("3000", 1L));

        assertEquals(new BigDecimal("3000.00"), salvo.getValor());
        assertEquals("Compras", salvo.getDescricao());
        assertEquals(mercado, salvo.getCategoria());
        assertEquals(usuario, salvo.getUsuario());
    }

    @Test
    void naoCriaLancamentoComCategoriaDeOutroUsuario() {
        when(categoriaService.buscar(usuario, 99L))
                .thenThrow(new ResponseStatusException(HttpStatus.NOT_FOUND, "Categoria não encontrada"));

        assertThrows(ResponseStatusException.class, () -> lancamentoService.criar(usuario, dados("10", 99L)));
        verify(lancamentoRepository, never()).save(any());
    }

    @Test
    void buscarLancamentoDeOutroUsuarioDa404() {
        when(lancamentoRepository.findByIdAndUsuario(5L, usuario)).thenReturn(Optional.empty());

        ResponseStatusException erro = assertThrows(ResponseStatusException.class,
                () -> lancamentoService.buscar(usuario, 5L));
        assertEquals(HttpStatus.NOT_FOUND, erro.getStatusCode());
    }

    @Test
    void listarBuscaDoPrimeiroAoUltimoDiaDoMes() {
        when(lancamentoRepository.findByUsuarioAndDataBetweenOrderByDataDescIdDesc(
                usuario, LocalDate.of(2026, 2, 1), LocalDate.of(2026, 2, 28))).thenReturn(List.of());

        assertEquals(0, lancamentoService.listar(usuario, YearMonth.of(2026, 2)).size());
    }
}
