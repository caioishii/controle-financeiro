package br.com.caioishii.financeiro.dto;

import br.com.caioishii.financeiro.entity.TipoLancamento;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

import java.math.BigDecimal;
import java.time.LocalDate;

public record LancamentoRequest(
        @NotNull(message = "o valor é obrigatório")
        @Positive(message = "o valor precisa ser maior que zero")
        @Digits(integer = 10, fraction = 2, message = "o valor pode ter no máximo 2 casas decimais")
        BigDecimal valor,

        @NotNull(message = "o tipo é obrigatório")
        TipoLancamento tipo,

        @NotNull(message = "a data é obrigatória")
        LocalDate data,

        @Size(max = 200, message = "a descrição pode ter no máximo 200 caracteres")
        String descricao,

        @NotNull(message = "a categoria é obrigatória")
        Long categoriaId
) {
}
