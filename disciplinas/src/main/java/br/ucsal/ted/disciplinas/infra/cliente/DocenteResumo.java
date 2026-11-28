package br.ucsal.ted.disciplinas.infra.cliente;

/** Cópia do contrato devolvido pelo MS Pessoas em GET /api/docentes/{id}/resumo. */
public record DocenteResumo(Long id, String matricula, String nomeCompleto, Long centroAcademicoId, boolean ativo) {
}
