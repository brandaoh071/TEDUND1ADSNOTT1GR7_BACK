package br.ucsal.ted.disciplinas.infra.cliente;

/** Lançada quando outro microsserviço necessário para a operação está fora do ar. */
public class ServicoIndisponivelException extends RuntimeException {

    public ServicoIndisponivelException(String servico, Throwable causa) {
        super("O serviço " + servico + " está indisponível no momento. Tente novamente em instantes.", causa);
    }
}
