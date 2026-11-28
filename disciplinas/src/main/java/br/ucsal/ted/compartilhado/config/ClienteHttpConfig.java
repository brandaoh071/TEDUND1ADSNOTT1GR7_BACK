package br.ucsal.ted.compartilhado.config;

import br.ucsal.ted.compartilhado.seguranca.TokenAtual;
import org.springframework.cloud.client.loadbalancer.LoadBalanced;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Primary;
import org.springframework.http.HttpHeaders;
import org.springframework.web.client.RestClient;

/**
 * Dois RestClient.Builder:
 *  - o @Primary é comum (usado pelo próprio Spring/Eureka para falar com http://localhost:8761);
 *  - o @LoadBalanced resolve o nome registrado no Eureka, por exemplo http://ms-estrutura/api/cursos/1/resumo,
 *    e repassa automaticamente o JWT do usuário logado.
 * Para usar o balanceado, injete com a anotação @LoadBalanced no parâmetro.
 */
@Configuration
public class ClienteHttpConfig {

    @Bean
    @Primary
    public RestClient.Builder restClientBuilder() {
        return RestClient.builder();
    }

    @Bean
    @LoadBalanced
    public RestClient.Builder restClientBuilderBalanceado() {
        return RestClient.builder()
                .requestInterceptor((request, body, execution) -> {
                    TokenAtual.valor().ifPresent(token ->
                            request.getHeaders().set(HttpHeaders.AUTHORIZATION, "Bearer " + token));
                    return execution.execute(request, body);
                });
    }
}
