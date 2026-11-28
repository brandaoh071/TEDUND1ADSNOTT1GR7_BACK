package br.ucsal.ted.disciplinas.infra.cliente;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.cloud.client.loadbalancer.LoadBalanced;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;

import java.util.Collection;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.function.Function;
import java.util.stream.Collectors;

/**
 * Adapter (porta de saída) para o MS Estrutura. No monólito era a interface EstruturaApi;
 * agora é uma chamada HTTP descoberta pelo Eureka (http://ms-estrutura).
 */
@Component
public class EstruturaClient {

    private static final String SERVICO = "ms-estrutura";

    private final RestClient cliente;

    public EstruturaClient(@LoadBalanced RestClient.Builder restClientBuilderBalanceado,
                           @Value("${app.servicos.estrutura:http://ms-estrutura}") String urlBase) {
        this.cliente = restClientBuilderBalanceado.clone().baseUrl(urlBase).build();
    }

    /** Usado para validar o curso no cadastro: se o serviço estiver fora, a operação falha (503). */
    public Optional<CursoResumo> buscarCurso(Long id) {
        try {
            return Optional.ofNullable(cliente.get().uri("/api/cursos/{id}/resumo", id)
                    .retrieve().body(CursoResumo.class));
        } catch (HttpClientErrorException e) {
            if (e.getStatusCode() == HttpStatus.NOT_FOUND) {
                return Optional.empty();
            }
            throw new ServicoIndisponivelException(SERVICO, e);
        } catch (RestClientException e) {
            throw new ServicoIndisponivelException(SERVICO, e);
        }
    }

    /** Versão tolerante a falha: usada só para mostrar a sigla do curso na resposta. */
    public Optional<CursoResumo> buscarCursoSeDisponivel(Long id) {
        try {
            return buscarCurso(id);
        } catch (ServicoIndisponivelException e) {
            return Optional.empty();
        }
    }

    /** Busca vários cursos de uma vez (listagem). Se o serviço estiver fora, devolve vazio. */
    public Map<Long, CursoResumo> buscarCursos(Collection<Long> ids) {
        if (ids == null || ids.isEmpty()) {
            return Map.of();
        }
        try {
            List<CursoResumo> cursos = cliente.get()
                    .uri(u -> u.path("/api/cursos/resumos").queryParam("ids", ids.toArray()).build())
                    .retrieve().body(new ParameterizedTypeReference<List<CursoResumo>>() { });
            return cursos == null ? Map.of()
                    : cursos.stream().collect(Collectors.toMap(CursoResumo::id, Function.identity()));
        } catch (RestClientException e) {
            return Map.of();
        }
    }
}
