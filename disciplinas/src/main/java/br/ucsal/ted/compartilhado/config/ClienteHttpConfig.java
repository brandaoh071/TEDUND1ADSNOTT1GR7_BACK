package br.ucsal.ted.compartilhado.config;

import br.ucsal.ted.compartilhado.seguranca.TokenAtual;
import org.springframework.cloud.client.loadbalancer.LoadBalanced;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Primary;
import org.springframework.http.HttpHeaders;
import org.springframework.web.client.RestClient;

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
