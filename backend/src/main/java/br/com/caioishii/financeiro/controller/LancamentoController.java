package br.com.caioishii.financeiro.controller;

import br.com.caioishii.financeiro.dto.LancamentoRequest;
import br.com.caioishii.financeiro.dto.LancamentoResponse;
import br.com.caioishii.financeiro.entity.Usuario;
import br.com.caioishii.financeiro.service.LancamentoService;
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
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import java.time.YearMonth;
import java.util.List;

@RestController
@RequestMapping("/api/lancamentos")
public class LancamentoController {

    private final LancamentoService lancamentoService;
    private final UsuarioService usuarioService;

    public LancamentoController(LancamentoService lancamentoService, UsuarioService usuarioService) {
        this.lancamentoService = lancamentoService;
        this.usuarioService = usuarioService;
    }

    // GET /api/lancamentos?mes=2026-12 (sem o parâmetro, usa o mês atual)
    @GetMapping
    public List<LancamentoResponse> listar(@RequestParam(required = false) YearMonth mes,
                                           Authentication autenticacao) {
        Usuario usuario = usuarioService.buscarPorEmail(autenticacao.getName());
        YearMonth mesFiltro = mes != null ? mes : YearMonth.now();
        return lancamentoService.listar(usuario, mesFiltro).stream().map(LancamentoResponse::de).toList();
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public LancamentoResponse criar(@RequestBody @Valid LancamentoRequest dados, Authentication autenticacao) {
        Usuario usuario = usuarioService.buscarPorEmail(autenticacao.getName());
        return LancamentoResponse.de(lancamentoService.criar(usuario, dados));
    }

    @PutMapping("/{id}")
    public LancamentoResponse atualizar(@PathVariable Long id, @RequestBody @Valid LancamentoRequest dados,
                                        Authentication autenticacao) {
        Usuario usuario = usuarioService.buscarPorEmail(autenticacao.getName());
        return LancamentoResponse.de(lancamentoService.atualizar(usuario, id, dados));
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void remover(@PathVariable Long id, Authentication autenticacao) {
        Usuario usuario = usuarioService.buscarPorEmail(autenticacao.getName());
        lancamentoService.remover(usuario, id);
    }
}
