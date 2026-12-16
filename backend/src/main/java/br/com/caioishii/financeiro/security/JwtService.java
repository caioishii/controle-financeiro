package br.com.caioishii.financeiro.security;

import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import javax.crypto.SecretKey;
import java.nio.charset.StandardCharsets;
import java.util.Date;

@Service
public class JwtService {

    private static final long VALIDADE_MS = 24 * 60 * 60 * 1000; // 24 horas

    private final SecretKey chave;

    // A chave vem da variável de ambiente JWT_SECRET (application.properties)
    public JwtService(@Value("${jwt.secret}") String segredo) {
        this.chave = Keys.hmacShaKeyFor(segredo.getBytes(StandardCharsets.UTF_8));
    }

    public String gerarToken(String email) {
        return Jwts.builder()
                .subject(email)
                .issuedAt(new Date())
                .expiration(new Date(System.currentTimeMillis() + VALIDADE_MS))
                .signWith(chave)
                .compact();
    }

    // Lança JwtException se o token foi alterado ou já venceu
    public String extrairEmail(String token) {
        return Jwts.parser().verifyWith(chave).build()
                .parseSignedClaims(token).getPayload().getSubject();
    }
}
