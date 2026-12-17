package br.com.caioishii.financeiro.dto;

import java.math.BigDecimal;
import java.util.List;

public record ResumoResponse(String mes, BigDecimal receitas, BigDecimal despesas, BigDecimal saldo,
                             List<DespesaPorCategoria> despesasPorCategoria) {

    public record DespesaPorCategoria(String categoria, BigDecimal total) {
    }
}
