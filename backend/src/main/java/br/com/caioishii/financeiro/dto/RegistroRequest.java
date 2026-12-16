package br.com.caioishii.financeiro.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record RegistroRequest(
        @NotBlank(message = "o nome é obrigatório")
        String nome,

        @NotBlank(message = "o e-mail é obrigatório")
        @Email(message = "o e-mail é inválido")
        String email,

        @NotBlank(message = "a senha é obrigatória")
        @Size(min = 6, message = "a senha precisa ter pelo menos 6 caracteres")
        String senha
) {
}
