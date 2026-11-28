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
 * Adapter (porta de saída) para o MS Pessoas. No monólito era a interface PessoasApi.
 * Endpoints que o MS Pessoas precisa expor (liberados para qualquer usuário autenticado):
 *   GET /api/docentes/{id}/resumo
 *   GET /api/docentes/resumos?ids=1,2
 *   GET /api/docentes/por-usuario/{usuarioId}
 * Todos devolvem DocenteResumo { id, matricula, nomeCompleto, centroAcademicoId, ativo }.
 */
@Component
public class PessoasClient {

    private static final String SERVICO = "ms-pessoas";

    private final RestClient cliente;

    public PessoasClient(@LoadBalanced RestClient.Builder restClientBuilderBalanceado,
                         @Value("${app.servicos.pessoas:http://ms-pessoas}") String urlBase) {
        this.cliente = restClientBuilderBalanceado.clone().baseUrl(urlBase).build();
    }

    public Optional<DocenteResumo> buscarDocente(Long id) {
        return buscarUm("/api/docentes/{id}/resumo", id);
    }

    public Optional<DocenteResumo> buscarDocentePorUsuario(Long usuarioId) {
        if (usuarioId == null) {
            return Optional.empty();
        }
        return buscarUm("/api/docentes/por-usuario/{usuarioId}", usuarioId);
    }

    /** Versão tolerante a falha: usada só para mostrar o nome do docente na resposta. */
    public Optional<DocenteResumo> buscarDocenteSeDisponivel(Long id) {
        try {
            return buscarDocente(id);
        } catch (ServicoIndisponivelException e) {
            return Optional.empty();
        }
    }

    /** Busca vários docentes de uma vez (listagem). Se o serviço estiver fora, devolve vazio. */
    public Map<Long, DocenteResumo> buscarDocentes(Collection<Long> ids) {
        if (ids == null || ids.isEmpty()) {
            return Map.of();
        }
        try {
            List<DocenteResumo> docentes = cliente.get()
                    .uri(u -> u.path("/api/docentes/resumos").queryParam("ids", ids.toArray()).build())
                    .retrieve().body(new ParameterizedTypeReference<List<DocenteResumo>>() { });
            return docentes == null ? Map.of()
                    : docentes.stream().collect(Collectors.toMap(DocenteResumo::id, Function.identity()));
        } catch (RestClientException e) {
            return Map.of();
        }
    }

    private Optional<DocenteResumo> buscarUm(String caminho, Object variavel) {
        try {
            return Optional.ofNullable(cliente.get().uri(caminho, variavel).retrieve().body(DocenteResumo.class));
        } catch (HttpClientErrorException e) {
            if (e.getStatusCode() == HttpStatus.NOT_FOUND) {
                return Optional.empty();
            }
            throw new ServicoIndisponivelException(SERVICO, e);
        } catch (RestClientException e) {
            throw new ServicoIndisponivelException(SERVICO, e);
        }
    }
}
