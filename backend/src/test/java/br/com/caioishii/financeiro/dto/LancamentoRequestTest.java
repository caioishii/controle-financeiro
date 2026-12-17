package br.com.caioishii.financeiro.dto;

import br.com.caioishii.financeiro.entity.TipoLancamento;
import jakarta.validation.ConstraintViolation;
import jakarta.validation.Validation;
import jakarta.validation.Validator;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

// Confere as regras de validação do lançamento sem subir o Spring
class LancamentoRequestTest {

    private final Validator validator = Validation.buildDefaultValidatorFactory().getValidator();

    private List<String> erros(LancamentoRequest dados) {
        return validator.validate(dados).stream().map(ConstraintViolation::getMessage).toList();
    }

    @Test
    void lancamentoCompletoNaoTemErros() {
        LancamentoRequest dados = new LancamentoRequest(new BigDecimal("10.50"), TipoLancamento.DESPESA,
                LocalDate.of(2026, 12, 1), "Lanche", 1L);
        assertTrue(erros(dados).isEmpty());
    }

    @Test
    void valorPrecisaSerMaiorQueZero() {
        LancamentoRequest dados = new LancamentoRequest(BigDecimal.ZERO, TipoLancamento.DESPESA,
                LocalDate.of(2026, 12, 1), null, 1L);
        assertEquals(List.of("o valor precisa ser maior que zero"), erros(dados));
    }

    @Test
    void valorNaoPodeTerTresCasasDecimais() {
        LancamentoRequest dados = new LancamentoRequest(new BigDecimal("10.123"), TipoLancamento.DESPESA,
                LocalDate.of(2026, 12, 1), null, 1L);
        assertEquals(List.of("o valor pode ter no máximo 2 casas decimais"), erros(dados));
    }

    @Test
    void dataTipoECategoriaSaoObrigatorios() {
        LancamentoRequest dados = new LancamentoRequest(new BigDecimal("5"), null, null, null, null);
        List<String> erros = erros(dados);
        assertEquals(3, erros.size());
        assertTrue(erros.contains("a data é obrigatória"));
        assertTrue(erros.contains("o tipo é obrigatório"));
        assertTrue(erros.contains("a categoria é obrigatória"));
    }
}
