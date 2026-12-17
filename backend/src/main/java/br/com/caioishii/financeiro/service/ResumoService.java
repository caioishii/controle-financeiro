package br.com.caioishii.financeiro.service;

import br.com.caioishii.financeiro.dto.ResumoResponse;
import br.com.caioishii.financeiro.dto.ResumoResponse.DespesaPorCategoria;
import br.com.caioishii.financeiro.entity.Lancamento;
import br.com.caioishii.financeiro.entity.TipoLancamento;
import br.com.caioishii.financeiro.entity.Usuario;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.YearMonth;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;

@Service
public class ResumoService {

    private final LancamentoService lancamentoService;

    public ResumoService(LancamentoService lancamentoService) {
        this.lancamentoService = lancamentoService;
    }

    public ResumoResponse gerar(Usuario usuario, YearMonth mes) {
        BigDecimal receitas = BigDecimal.ZERO.setScale(2);
        BigDecimal despesas = BigDecimal.ZERO.setScale(2);
        // TreeMap deixa as categorias em ordem alfabética
        Map<String, BigDecimal> porCategoria = new TreeMap<>();

        for (Lancamento lancamento : lancamentoService.listar(usuario, mes)) {
            if (lancamento.getTipo() == TipoLancamento.RECEITA) {
                receitas = receitas.add(lancamento.getValor());
            } else {
                despesas = despesas.add(lancamento.getValor());
                porCategoria.merge(lancamento.getCategoria().getNome(), lancamento.getValor(), BigDecimal::add);
            }
        }

        List<DespesaPorCategoria> despesasPorCategoria = new ArrayList<>();
        for (Map.Entry<String, BigDecimal> item : porCategoria.entrySet()) {
            despesasPorCategoria.add(new DespesaPorCategoria(item.getKey(), item.getValue()));
        }

        return new ResumoResponse(mes.toString(), receitas, despesas, receitas.subtract(despesas),
                despesasPorCategoria);
    }
}
