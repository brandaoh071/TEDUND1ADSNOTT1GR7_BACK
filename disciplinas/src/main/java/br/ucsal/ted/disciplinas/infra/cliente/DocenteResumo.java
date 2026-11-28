package br.ucsal.ted.disciplinas.infra.cliente;


public record DocenteResumo(Long id, String matricula, String nomeCompleto, Long centroAcademicoId, boolean ativo) {
}
