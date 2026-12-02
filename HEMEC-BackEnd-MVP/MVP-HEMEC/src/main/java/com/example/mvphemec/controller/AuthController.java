package com.example.mvphemec.controller;

import com.example.mvphemec.service.TokenService;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/auth")
public class AuthController {
    private final TokenService tokenService;

    public AuthController(TokenService tokenService) {
        this.tokenService = tokenService;
    }

    @PostMapping("/login")
    public TokenResponse login(@Valid @RequestBody LoginRequest request) {
        return tokenService.login(request.username(), request.password());
    }

    public record LoginRequest(@NotBlank String username, @NotBlank String password) {
        @Override public String toString() { return "LoginRequest[credenciais omitidas]"; }
    }
    public record TokenResponse(String accessToken, String tokenType, long expiresInSeconds) {
        @Override public String toString() { return "TokenResponse[token omitido]"; }
    }
}
