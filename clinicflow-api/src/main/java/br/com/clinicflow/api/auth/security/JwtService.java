
package br.com.clinicflow.api.auth.security;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.io.Decoders;
import io.jsonwebtoken.security.Keys;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Service;

import javax.crypto.SecretKey;

import java.time.Instant;
import java.util.Date;
import java.util.Objects;

@Service
public class JwtService {

    private final SecretKey secretKey;
    private final long expirationSeconds;

    public JwtService(
            @Value("${api.security.token.secret}") String secret,
            @Value("${api.security.token.expiration-seconds:3600}")
            long expirationSeconds
    ) {

        if (secret == null || secret.isBlank()) {
            throw new IllegalArgumentException(
                    "O segredo JWT não pode ser vazio."
            );
        }

        if (expirationSeconds <= 0) {
            throw new IllegalArgumentException(
                    "O tempo de expiração do JWT deve ser maior que zero."
            );
        }

        byte[] keyBytes = Decoders.BASE64.decode(secret);

        if (keyBytes.length < 32) {
            throw new IllegalArgumentException(
                    "A chave JWT deve possuir pelo menos 32 bytes após decodificação Base64."
            );
        }

        this.secretKey = Keys.hmacShaKeyFor(keyBytes);
        this.expirationSeconds = expirationSeconds;
    }

    public String gerarToken(UserDetails userDetails) {

        if (userDetails == null) {
            throw new IllegalArgumentException(
                    "Os dados do usuário não podem ser nulos."
            );
        }

        GrantedAuthority authority = userDetails.getAuthorities()
                .stream()
                .findFirst()
                .orElseThrow(() -> new IllegalArgumentException(
                        "O usuário precisa possuir pelo menos uma autoridade."
                ));

        Instant agora = Instant.now();
        Instant expiracao = agora.plusSeconds(expirationSeconds);

        return Jwts.builder()
                .subject(userDetails.getUsername())
                .claim("role", authority.getAuthority())
                .issuedAt(Date.from(agora))
                .expiration(Date.from(expiracao))
                .signWith(secretKey)
                .compact();
    }

    public String extrairEmail(String token) {
        return extrairClaims(token).getSubject();
    }

    public boolean tokenValido(
            String token,
            UserDetails userDetails
    ) {

        if (token == null || token.isBlank() || userDetails == null) {
            return false;
        }

        Claims claims = extrairClaims(token);

        String email = claims.getSubject();
        Date expiracao = claims.getExpiration();

        return email != null
                && Objects.equals(email, userDetails.getUsername())
                && expiracao != null
                && expiracao.after(new Date());
    }

    private Claims extrairClaims(String token) {

        return Jwts.parser()
                .verifyWith(secretKey)
                .build()
                .parseSignedClaims(token)
                .getPayload();
    }

    public long getExpirationSeconds() {
        return expirationSeconds;
    }
}
