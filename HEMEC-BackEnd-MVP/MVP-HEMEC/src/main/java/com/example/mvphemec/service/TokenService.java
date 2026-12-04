package com.example.mvphemec.service;

import com.example.mvphemec.controller.AuthController;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.oauth2.jose.jws.MacAlgorithm;
import org.springframework.security.oauth2.jwt.JwtClaimsSet;
import org.springframework.security.oauth2.jwt.JwtEncoder;
import org.springframework.security.oauth2.jwt.JwtEncoderParameters;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.time.Instant;
import java.time.temporal.ChronoUnit;

@Service
public class TokenService {
    private static final long TOKEN_TTL_SECONDS = 3600;
    private final JwtEncoder jwtEncoder;
    private final PasswordEncoder passwordEncoder;
    private final String username;
    private final String passwordHash;
    private final String role;

    public TokenService(JwtEncoder jwtEncoder, PasswordEncoder passwordEncoder,
                        @Value("${hemec.security.user.username}") String username,
                        @Value("${hemec.security.user.password-hash}") String passwordHash,
                        @Value("${hemec.security.user.role:ADMIN}") String role) {
        this.jwtEncoder = jwtEncoder;
        this.passwordEncoder = passwordEncoder;
        this.username = username;
        this.passwordHash = passwordHash;
        this.role = role;
    }

    public AuthController.TokenResponse login(String user, String password) {
        if (!username.equals(user) || !passwordEncoder.matches(password, passwordHash)) {
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Usuário ou senha inválidos");
        }
        Instant now = Instant.now();
        JwtClaimsSet claims = JwtClaimsSet.builder()
                .issuer("hemec")
                .issuedAt(now)
                .expiresAt(now.plus(TOKEN_TTL_SECONDS, ChronoUnit.SECONDS))
                .subject(username)
                .claim("scope", role)
                .build();
        String token = jwtEncoder.encode(JwtEncoderParameters.from(
                org.springframework.security.oauth2.jwt.JwsHeader.with(MacAlgorithm.HS256).build(), claims)).getTokenValue();
        return new AuthController.TokenResponse(token, "Bearer", TOKEN_TTL_SECONDS);
    }
}
