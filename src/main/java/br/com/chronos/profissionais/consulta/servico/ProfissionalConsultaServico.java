package br.com.chronos.profissionais.consulta.servico;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import br.com.chronos.profissionais.consulta.api.dto.ProfissionalResposta;
import br.com.chronos.profissionais.consulta.api.dto.ProjetoResumoResposta;
import br.com.chronos.profissionais.consulta.api.dto.ProjetoVinculadoResposta;
import br.com.chronos.profissionais.consulta.dominio.Profissional;
import br.com.chronos.profissionais.consulta.dominio.ProfissionalProjeto;
import br.com.chronos.profissionais.consulta.repositorio.ProfissionalProjetoRepositorio;
import br.com.chronos.profissionais.consulta.repositorio.ProfissionalRepositorio;
import br.com.chronos.profissionais.consulta.repositorio.ProjetoRepositorio;
import jakarta.persistence.EntityNotFoundException;

@Service
public class ProfissionalConsultaServico {

    private final ProfissionalRepositorio profissionalRepositorio;
    private final ProjetoRepositorio projetoRepositorio;
    private final ProfissionalProjetoRepositorio profissionalProjetoRepositorio;

    public ProfissionalConsultaServico(ProfissionalRepositorio profissionalRepositorio,
            ProjetoRepositorio projetoRepositorio,
            ProfissionalProjetoRepositorio profissionalProjetoRepositorio) {
        this.profissionalRepositorio = profissionalRepositorio;
        this.projetoRepositorio = projetoRepositorio;
        this.profissionalProjetoRepositorio = profissionalProjetoRepositorio;
    }

    @Cacheable(value = "profissionais")
    public List<ProfissionalResposta> listar() {
        List<Profissional> profissionais = profissionalRepositorio.findAll();
        if (profissionais.isEmpty()) return List.of();

        List<Integer> ids = profissionais.stream().map(Profissional::getId).toList();
        Map<Integer, List<ProfissionalProjeto>> vinculosPorProfissional =
                profissionalProjetoRepositorio.buscarPorProfissionaisComProjeto(ids)
                        .stream()
                        .collect(Collectors.groupingBy(pp -> pp.getProfissional().getId()));

        return profissionais.stream()
                .map(p -> toResposta(p, vinculosPorProfissional.getOrDefault(p.getId(), List.of())))
                .toList();
    }

    @Cacheable(value = "profissional", key = "#id")
    public ProfissionalResposta buscarPorId(int id) {
        Profissional profissional = buscarProfissionalOuFalhar(id);
        return toResposta(profissional, listarProjetosVinculadosInterno(id));
    }

    @Cacheable(value = "projetos-vinculados", key = "#profissionalId")
    @Transactional(readOnly = true)
    public List<ProjetoVinculadoResposta> listarProjetosVinculados(int profissionalId) {
        buscarProfissionalOuFalhar(profissionalId);
        return toProjetoVinculadoResposta(listarProjetosVinculadosInterno(profissionalId));
    }

    @Cacheable(value = "projetos-disponiveis")
    @Transactional(readOnly = true)
    public List<ProjetoResumoResposta> listarProjetosDisponiveis() {
        return projetoRepositorio.findAll()
                .stream()
                .map(projeto -> new ProjetoResumoResposta(
                        projeto.getId(),
                        projeto.getNome(),
                        projeto.getCodigo(),
                        projeto.getValorHoraBase().doubleValue()))
                .toList();
    }

    private List<ProfissionalProjeto> listarProjetosVinculadosInterno(int profissionalId) {
        return profissionalProjetoRepositorio.buscarPorProfissionalComProjeto(profissionalId);
    }

    private List<ProjetoVinculadoResposta> toProjetoVinculadoResposta(List<ProfissionalProjeto> vinculos) {
        return vinculos.stream()
                .map(v -> new ProjetoVinculadoResposta(
                        v.getProjeto().getId(),
                        v.getProjeto().getNome(),
                        v.getProjeto().getCodigo(),
                        v.getValorHora().doubleValue()))
                .toList();
    }

    private Profissional buscarProfissionalOuFalhar(int id) {
        return profissionalRepositorio.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Profissional nao encontrado."));
    }

    private ProfissionalResposta toResposta(Profissional profissional, List<ProfissionalProjeto> vinculos) {
        return new ProfissionalResposta(
                profissional.getId(),
                profissional.getNome(),
                profissional.getEmail(),
                profissional.getAtivo(),
                profissional.getCargoId(),
                toProjetoVinculadoResposta(vinculos));
    }
}