package br.com.chronos.profissionais.consulta.api;

import java.util.List;
import java.util.Map;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import br.com.chronos.profissionais.consulta.api.dto.ProfissionalResposta;
import br.com.chronos.profissionais.consulta.api.dto.ProjetoResumoResposta;
import br.com.chronos.profissionais.consulta.api.dto.ProjetoVinculadoResposta;
import br.com.chronos.profissionais.consulta.servico.ProfissionalConsultaServico;
import jakarta.persistence.EntityNotFoundException;

@RestController
@RequestMapping("/api/profissionais")
@CrossOrigin(origins = "*")
public class ProfissionalConsultaControlador {

    private final ProfissionalConsultaServico consultaServico;

    public ProfissionalConsultaControlador(ProfissionalConsultaServico consultaServico) {
        this.consultaServico = consultaServico;
    }

    @GetMapping
    public List<ProfissionalResposta> listar() {
        return consultaServico.listar();
    }

    @GetMapping("/{id}")
    public ProfissionalResposta buscarPorId(@PathVariable int id) {
        return consultaServico.buscarPorId(id);
    }

    @GetMapping("/projetos")
    public List<ProjetoResumoResposta> listarProjetosDisponiveis() {
        return consultaServico.listarProjetosDisponiveis();
    }

    @GetMapping("/{id}/projetos")
    public List<ProjetoVinculadoResposta> listarProjetosVinculados(@PathVariable int id) {
        return consultaServico.listarProjetosVinculados(id);
    }

    @ExceptionHandler(EntityNotFoundException.class)
    public ResponseEntity<Map<String, String>> tratarNaoEncontrado(EntityNotFoundException ex) {
        return ResponseEntity.status(HttpStatus.NOT_FOUND).body(Map.of("erro", ex.getMessage()));
    }
}