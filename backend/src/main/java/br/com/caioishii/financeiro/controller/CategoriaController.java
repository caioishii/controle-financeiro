package br.com.caioishii.financeiro.controller;

import br.com.caioishii.financeiro.dto.CategoriaRequest;
import br.com.caioishii.financeiro.dto.CategoriaResponse;
import br.com.caioishii.financeiro.entity.Usuario;
import br.com.caioishii.financeiro.service.CategoriaService;
import br.com.caioishii.financeiro.service.UsuarioService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/categorias")
public class CategoriaController {

    private final CategoriaService categoriaService;
    private final UsuarioService usuarioService;

    public CategoriaController(CategoriaService categoriaService, UsuarioService usuarioService) {
        this.categoriaService = categoriaService;
        this.usuarioService = usuarioService;
    }

    // O Spring passa o usuário logado em "autenticacao"; o getName() é o e-mail que veio no token
    @GetMapping
    public List<CategoriaResponse> listar(Authentication autenticacao) {
        Usuario usuario = usuarioService.buscarPorEmail(autenticacao.getName());
        return categoriaService.listar(usuario).stream().map(CategoriaResponse::de).toList();
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public CategoriaResponse criar(@RequestBody @Valid CategoriaRequest dados, Authentication autenticacao) {
        Usuario usuario = usuarioService.buscarPorEmail(autenticacao.getName());
        return CategoriaResponse.de(categoriaService.criar(usuario, dados));
    }

    @PutMapping("/{id}")
    public CategoriaResponse atualizar(@PathVariable Long id, @RequestBody @Valid CategoriaRequest dados,
                                       Authentication autenticacao) {
        Usuario usuario = usuarioService.buscarPorEmail(autenticacao.getName());
        return CategoriaResponse.de(categoriaService.atualizar(usuario, id, dados));
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void remover(@PathVariable Long id, Authentication autenticacao) {
        Usuario usuario = usuarioService.buscarPorEmail(autenticacao.getName());
        categoriaService.remover(usuario, id);
    }
}
