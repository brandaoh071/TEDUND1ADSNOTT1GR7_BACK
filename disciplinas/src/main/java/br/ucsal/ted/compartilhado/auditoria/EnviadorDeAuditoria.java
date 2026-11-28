package br.ucsal.ted.compartilhado.auditoria;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.cloud.client.loadbalancer.LoadBalanced;
import org.springframework.stereotype.Component;
import org.springframework.transaction.event.TransactionPhase;
import org.springframework.transaction.event.TransactionalEventListener;
import org.springframework.web.client.RestClient;

/**
 * No monólito o módulo auditoria escutava o EventoAuditoria em memória.
 * Agora a auditoria é outro microsserviço: depois do commit, o evento é enviado por HTTP
 * para o MS Auditoria (POST /api/auditoria/eventos). Se o MS Auditoria estiver fora do ar,
 * só registramos um aviso no log: a operação do usuário NÃO é desfeita.
 */
@Component
public class EnviadorDeAuditoria {

    private static final Logger log = LoggerFactory.getLogger(EnviadorDeAuditoria.class);

    private final RestClient cliente;
    private final boolean habilitado;
    private final String url;

    public EnviadorDeAuditoria(@LoadBalanced RestClient.Builder restClientBuilderBalanceado,
                               @Value("${app.auditoria.habilitada:true}") boolean habilitado,
                               @Value("${app.auditoria.url:http://ms-auditoria/api/auditoria/eventos}") String url) {
        this.cliente = restClientBuilderBalanceado.clone().build();
        this.habilitado = habilitado;
        this.url = url;
    }

    @TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT, fallbackExecution = true)
    public void enviar(EventoAuditoria evento) {
        if (!habilitado) {
            log.info("Auditoria (envio desligado): {}", evento);
            return;
        }
        try {
            cliente.post().uri(url).body(evento).retrieve().toBodilessEntity();
        } catch (Exception e) {
            log.warn("Não foi possível enviar o evento de auditoria ao MS Auditoria: {} | evento={}",
                    e.getMessage(), evento);
        }
    }
}
