package br.com.caioishii.financeiro.dto;

import br.com.caioishii.financeiro.entity.Categoria;

public record CategoriaResponse(Long id, String nome) {

    public static CategoriaResponse de(Categoria categoria) {
        return new CategoriaResponse(categoria.getId(), categoria.getNome());
    }
}
