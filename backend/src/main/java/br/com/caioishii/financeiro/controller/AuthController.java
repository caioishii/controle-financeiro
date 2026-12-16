package br.com.caioishii.financeiro.controller;

import br.com.caioishii.financeiro.dto.LoginRequest;
import br.com.caioishii.financeiro.dto.LoginResponse;
import br.com.caioishii.financeiro.dto.RegistroRequest;
import br.com.caioishii.financeiro.dto.UsuarioResponse;
import br.com.caioishii.financeiro.entity.Usuario;
import br.com.caioishii.financeiro.security.JwtService;
import br.com.caioishii.financeiro.service.UsuarioService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

    private final AuthenticationManager authenticationManager;
    private final JwtService jwtService;
    private final UsuarioService usuarioService;

    public AuthController(AuthenticationManager authenticationManager, JwtService jwtService,
                          UsuarioService usuarioService) {
        this.authenticationManager = authenticationManager;
        this.jwtService = jwtService;
        this.usuarioService = usuarioService;
    }

    @PostMapping("/registrar")
    @ResponseStatus(HttpStatus.CREATED)
    public UsuarioResponse registrar(@RequestBody @Valid RegistroRequest dados) {
        return UsuarioResponse.de(usuarioService.registrar(dados));
    }

    @PostMapping("/login")
    public LoginResponse login(@RequestBody @Valid LoginRequest dados) {
        String email = dados.email().trim().toLowerCase();
        // Confere e-mail e senha (BCrypt); se estiverem errados, lança BadCredentialsException
        authenticationManager.authenticate(new UsernamePasswordAuthenticationToken(email, dados.senha()));
        Usuario usuario = usuarioService.buscarPorEmail(email);
        return new LoginResponse(jwtService.gerarToken(email), usuario.getNome());
    }
}
