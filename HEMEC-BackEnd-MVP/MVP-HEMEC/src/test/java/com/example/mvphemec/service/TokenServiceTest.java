package com.example.mvphemec.service;

import com.example.mvphemec.controller.AuthController;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.oauth2.jwt.JwtEncoder;
import org.springframework.security.oauth2.jwt.JwtEncoderParameters;
import org.springframework.web.server.ResponseStatusException;

import java.time.Instant;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

class TokenServiceTest {
    private JwtEncoder jwtEncoder;
    private TokenService service;

    @BeforeEach
    void setUp() {
        jwtEncoder = mock(JwtEncoder.class);
        BCryptPasswordEncoder passwords = new BCryptPasswordEncoder();
        service = new TokenService(jwtEncoder, passwords, "hemec-test",
                passwords.encode("senha-teste"), "ADMIN");
        when(jwtEncoder.encode(any(JwtEncoderParameters.class))).thenReturn(
                Jwt.withTokenValue("token-assinado")
                        .header("alg", "HS256")
                        .subject("hemec-test")
                        .issuedAt(Instant.now())
                        .expiresAt(Instant.now().plusSeconds(3600))
                        .claim("scope", "ADMIN")
                        .build());
    }

    @Test
    void autenticaSenhaCorretaEEmiteBearerToken() {
        AuthController.TokenResponse response = service.login("hemec-test", "senha-teste");

        assertEquals("token-assinado", response.accessToken());
        assertEquals("Bearer", response.tokenType());
        assertEquals(3600, response.expiresInSeconds());
        verify(jwtEncoder).encode(any(JwtEncoderParameters.class));
    }

    @Test
    void rejeitaUsuarioOuSenhaInvalidos() {
        assertEquals(401, assertThrows(ResponseStatusException.class,
                () -> service.login("hemec-test", "incorreta")).getStatusCode().value());
        assertEquals(401, assertThrows(ResponseStatusException.class,
                () -> service.login("outro", "senha-teste")).getStatusCode().value());
        verifyNoInteractions(jwtEncoder);
    }
}
