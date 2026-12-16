package br.com.caioishii.financeiro.dto;

import br.com.caioishii.financeiro.entity.Lancamento;
import br.com.caioishii.financeiro.entity.TipoLancamento;

import java.math.BigDecimal;
import java.time.LocalDate;

public record LancamentoResponse(Long id, BigDecimal valor, TipoLancamento tipo, LocalDate data,
                                 String descricao, Long categoriaId, String categoriaNome) {

    public static LancamentoResponse de(Lancamento lancamento) {
        return new LancamentoResponse(
                lancamento.getId(),
                lancamento.getValor(),
                lancamento.getTipo(),
                lancamento.getData(),
                lancamento.getDescricao(),
                lancamento.getCategoria().getId(),
                lancamento.getCategoria().getNome());
    }
}
