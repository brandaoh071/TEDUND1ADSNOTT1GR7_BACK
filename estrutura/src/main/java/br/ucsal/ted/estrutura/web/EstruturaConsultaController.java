package br.ucsal.ted.estrutura.web;

import br.ucsal.ted.compartilhado.excecao.RecursoNaoEncontradoException;
import br.ucsal.ted.estrutura.api.CentroAcademicoResumo;
import br.ucsal.ted.estrutura.api.CursoResumo;
import br.ucsal.ted.estrutura.api.EstruturaApi;
import br.ucsal.ted.estrutura.api.IesFicha;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.Set;

/**
 * Consultas usadas pelos OUTROS microsserviços (Disciplinas, Pessoas, Solicitações, Relatórios).
 * No monólito isso era a interface EstruturaApi chamada em memória; agora é HTTP.
 * Qualquer usuário autenticado pode consultar (só leitura).
 */
@RestController
@Tag(name = "Estrutura - consultas entre serviços")
public class EstruturaConsultaController {

    private final EstruturaApi estrutura;

    public EstruturaConsultaController(EstruturaApi estrutura) {
        this.estrutura = estrutura;
    }

    @GetMapping("/api/cursos/{id}/resumo")
    @Operation(summary = "Resumo de um curso (id, sigla, descrição, centro, ativo)")
    public CursoResumo cursoResumo(@PathVariable Long id) {
        return estrutura.buscarCurso(id).orElseThrow(() -> new RecursoNaoEncontradoException("Curso", id));
    }

    @GetMapping("/api/cursos/resumos")
    @Operation(summary = "Resumo de vários cursos: ?ids=1,2,3")
    public List<CursoResumo> cursosResumo(@RequestParam(required = false) Set<Long> ids) {
        return ids == null || ids.isEmpty() ? List.of() : List.copyOf(estrutura.buscarCursos(ids).values());
    }

    @GetMapping("/api/centros-academicos/{id}/resumo")
    @Operation(summary = "Resumo de um centro acadêmico (id, nome, IES, ativo)")
    public CentroAcademicoResumo centroResumo(@PathVariable Long id) {
        return estrutura.buscarCentroAcademico(id)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Centro acadêmico", id));
    }

    @GetMapping("/api/centros-academicos/resumos")
    @Operation(summary = "Resumo de vários centros acadêmicos: ?ids=1,2,3")
    public List<CentroAcademicoResumo> centrosResumo(@RequestParam(required = false) Set<Long> ids) {
        return ids == null || ids.isEmpty() ? List.of()
                : List.copyOf(estrutura.buscarCentrosAcademicos(ids).values());
    }

    @GetMapping("/api/ies/estrutura-completa")
    @Operation(summary = "Árvore IES > Centros > Cursos (usada pelo relatório de estrutura)")
    public List<IesFicha> estruturaCompleta() {
        return estrutura.listarEstruturaCompleta();
    }
}
