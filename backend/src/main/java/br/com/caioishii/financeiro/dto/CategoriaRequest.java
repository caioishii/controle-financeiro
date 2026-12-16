package br.com.caioishii.financeiro.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record CategoriaRequest(
        @NotBlank(message = "o nome é obrigatório")
        @Size(max = 50, message = "o nome pode ter no máximo 50 caracteres")
        String nome
) {
}
