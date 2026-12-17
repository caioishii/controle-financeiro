package br.com.caioishii.financeiro.service;

import br.com.caioishii.financeiro.dto.ResumoResponse;
import br.com.caioishii.financeiro.entity.Categoria;
import br.com.caioishii.financeiro.entity.Lancamento;
import br.com.caioishii.financeiro.entity.TipoLancamento;
import br.com.caioishii.financeiro.entity.Usuario;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.YearMonth;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class ResumoServiceTest {

    @Mock
    private LancamentoService lancamentoService;

    @InjectMocks
    private ResumoService resumoService;

    private final Usuario usuario = new Usuario();
    private final YearMonth dezembro = YearMonth.of(2026, 12);

    private Lancamento lancamento(String valor, TipoLancamento tipo, String categoria) {
        Lancamento lancamento = new Lancamento();
        lancamento.setValor(new BigDecimal(valor));
        lancamento.setTipo(tipo);
        lancamento.setData(LocalDate.of(2026, 12, 10));
        lancamento.setCategoria(new Categoria(categoria, usuario));
        return lancamento;
    }

    @Test
    void somaReceitasDespesasESaldo() {
        when(lancamentoService.listar(usuario, dezembro)).thenReturn(List.of(
                lancamento("3000.00", TipoLancamento.RECEITA, "Salário"),
                lancamento("150.75", TipoLancamento.DESPESA, "Mercado"),
                lancamento("49.25", TipoLancamento.DESPESA, "Transporte")));

        ResumoResponse resumo = resumoService.gerar(usuario, dezembro);

        assertEquals("2026-12", resumo.mes());
        assertEquals(new BigDecimal("3000.00"), resumo.receitas());
        assertEquals(new BigDecimal("200.00"), resumo.despesas());
        assertEquals(new BigDecimal("2800.00"), resumo.saldo());
    }

    @Test
    void agrupaDespesasPorCategoriaEmOrdemAlfabetica() {
        when(lancamentoService.listar(usuario, dezembro)).thenReturn(List.of(
                lancamento("20.00", TipoLancamento.DESPESA, "Transporte"),
                lancamento("100.00", TipoLancamento.DESPESA, "Mercado"),
                lancamento("30.50", TipoLancamento.DESPESA, "Mercado"),
                lancamento("500.00", TipoLancamento.RECEITA, "Salário")));

        List<ResumoResponse.DespesaPorCategoria> porCategoria = resumoService.gerar(usuario, dezembro)
                .despesasPorCategoria();

        // A receita não entra na lista de despesas
        assertEquals(2, porCategoria.size());
        assertEquals("Mercado", porCategoria.get(0).categoria());
        assertEquals(new BigDecimal("130.50"), porCategoria.get(0).total());
        assertEquals("Transporte", porCategoria.get(1).categoria());
        assertEquals(new BigDecimal("20.00"), porCategoria.get(1).total());
    }

    @Test
    void saldoFicaNegativoQuandoGastaMaisDoQueRecebe() {
        when(lancamentoService.listar(usuario, dezembro)).thenReturn(List.of(
                lancamento("100.00", TipoLancamento.RECEITA, "Salário"),
                lancamento("250.10", TipoLancamento.DESPESA, "Aluguel")));

        assertEquals(new BigDecimal("-150.10"), resumoService.gerar(usuario, dezembro).saldo());
    }

    @Test
    void mesSemLancamentosDaTudoZero() {
        when(lancamentoService.listar(usuario, dezembro)).thenReturn(List.of());

        ResumoResponse resumo = resumoService.gerar(usuario, dezembro);

        assertEquals(new BigDecimal("0.00"), resumo.receitas());
        assertEquals(new BigDecimal("0.00"), resumo.despesas());
        assertEquals(new BigDecimal("0.00"), resumo.saldo());
        assertTrue(resumo.despesasPorCategoria().isEmpty());
    }
}
