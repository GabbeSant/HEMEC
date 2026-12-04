package com.example.mvphemec.config;

import java.security.Principal;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;
import org.springframework.web.server.ResponseStatusException;

@Component
public class UsuarioAutenticado {
    private final String login;
    private final Integer usuarioId;

    public UsuarioAutenticado(@Value("${hemec.security.user.username}") String login,
                              @Value("${hemec.security.user.id}") Integer usuarioId) {
        this.login = login;
        this.usuarioId = usuarioId;
    }

    public Integer verificar(Principal principal, Integer informado) {
        if (usuarioId == null || !login.equals(principal.getName())) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Conta sem vínculo com um usuário");
        }
        if (informado != null && !usuarioId.equals(informado)) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Usuário diferente da conta autenticada");
        }
        return usuarioId;
    }
}
