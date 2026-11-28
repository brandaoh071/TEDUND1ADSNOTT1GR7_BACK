package br.ucsal.ted.disciplinas.web;

import br.ucsal.ted.compartilhado.excecao.RecursoNaoEncontradoException;
import br.ucsal.ted.disciplinas.api.DisciplinaFicha;
import br.ucsal.ted.disciplinas.api.DisciplinaResumo;
import br.ucsal.ted.disciplinas.api.DisciplinasApi;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.Set;

/**
 * Consultas usadas pelos OUTROS microsserviços (Solicitações e Relatórios).
 * No monólito isso era a interface DisciplinasApi chamada em memória; agora é HTTP.
 */
@RestController
@Tag(name = "Disciplinas - consultas entre serviços")
public class DisciplinaConsultaController {

    private final DisciplinasApi disciplinas;

    public DisciplinaConsultaController(DisciplinasApi disciplinas) {
        this.disciplinas = disciplinas;
    }

    @GetMapping("/api/disciplinas/{id}/resumo")
    @Operation(summary = "Resumo de uma disciplina")
    public DisciplinaResumo resumo(@PathVariable Long id) {
        return disciplinas.buscar(id).orElseThrow(() -> new RecursoNaoEncontradoException("Disciplina", id));
    }

    @GetMapping("/api/disciplinas/resumos")
    @Operation(summary = "Resumo de várias disciplinas: ?ids=1,2,3")
    public List<DisciplinaResumo> resumos(@RequestParam(required = false) Set<Long> ids) {
        return ids == null || ids.isEmpty() ? List.of() : List.copyOf(disciplinas.buscarTodas(ids).values());
    }

    @GetMapping("/api/disciplinas/ativas")
    @Operation(summary = "Todas as disciplinas ativas (usado na criação de solicitações)")
    public List<DisciplinaResumo> ativas() {
        return disciplinas.listarAtivas();
    }

    @GetMapping("/api/disciplinas/colaborador")
    @Operation(summary = "Fichas das disciplinas de um colaborador (relatório do colaborador)")
    public List<DisciplinaFicha> doColaborador(@RequestParam(required = false) Long docenteId,
                                               @RequestParam String login) {
        return disciplinas.listarFichasDoColaborador(docenteId, login);
    }
}
