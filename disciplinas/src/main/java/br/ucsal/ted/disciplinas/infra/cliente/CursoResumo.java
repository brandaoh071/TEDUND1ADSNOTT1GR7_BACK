package br.ucsal.ted.disciplinas.infra.cliente;

/** Cópia do contrato devolvido pelo MS Estrutura em GET /api/cursos/{id}/resumo. */
public record CursoResumo(Long id, String sigla, String descricao, Long centroAcademicoId, boolean ativo) {
}
