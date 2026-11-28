package br.ucsal.ted.compartilhado.seguranca;

import org.springframework.boot.context.properties.ConfigurationProperties;

/**
 * Chave usada para VALIDAR o JWT emitido pelo MS Identidade.
 * Precisa ser exatamente a mesma chave (app.jwt.secret) configurada no MS Identidade.
 */
@ConfigurationProperties(prefix = "app.jwt")
public record JwtProperties(String secret) {
}
