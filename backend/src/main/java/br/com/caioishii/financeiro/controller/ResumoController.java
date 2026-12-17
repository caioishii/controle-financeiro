package br.com.caioishii.financeiro.controller;

import br.com.caioishii.financeiro.dto.ResumoResponse;
import br.com.caioishii.financeiro.entity.Usuario;
import br.com.caioishii.financeiro.service.ResumoService;
import br.com.caioishii.financeiro.service.UsuarioService;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.time.YearMonth;

@RestController
@RequestMapping("/api/resumo")
public class ResumoController {

    private final ResumoService resumoService;
    private final UsuarioService usuarioService;

    public ResumoController(ResumoService resumoService, UsuarioService usuarioService) {
        this.resumoService = resumoService;
        this.usuarioService = usuarioService;
    }

    // GET /api/resumo?mes=2026-12 (sem o parâmetro, usa o mês atual)
    @GetMapping
    public ResumoResponse resumo(@RequestParam(required = false) YearMonth mes, Authentication autenticacao) {
        Usuario usuario = usuarioService.buscarPorEmail(autenticacao.getName());
        return resumoService.gerar(usuario, mes != null ? mes : YearMonth.now());
    }
}
