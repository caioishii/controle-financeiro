package br.com.caioishii.financeiro.dto;

import br.com.caioishii.financeiro.entity.Usuario;

// O que a API devolve sobre um usuário (sem a senha)
public record UsuarioResponse(Long id, String nome, String email) {

    public static UsuarioResponse de(Usuario usuario) {
        return new UsuarioResponse(usuario.getId(), usuario.getNome(), usuario.getEmail());
    }
}
