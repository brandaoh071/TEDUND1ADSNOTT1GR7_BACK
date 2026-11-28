package br.ucsal.ted.compartilhado.seguranca;

import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.oauth2.jwt.Jwt;

import java.util.Optional;

/** Devolve o JWT da requisição atual, para repassar nas chamadas a outros microsserviços. */
public final class TokenAtual {

    private TokenAtual() {
    }

    public static Optional<String> valor() {
        Authentication autenticacao = SecurityContextHolder.getContext().getAuthentication();
        if (autenticacao != null && autenticacao.getPrincipal() instanceof Jwt jwt) {
            return Optional.of(jwt.getTokenValue());
        }
        return Optional.empty();
    }
}
