package br.ucsal.ted.disciplinas.infra.cliente;


public record CursoResumo(Long id, String sigla, String descricao, Long centroAcademicoId, boolean ativo) {
}
