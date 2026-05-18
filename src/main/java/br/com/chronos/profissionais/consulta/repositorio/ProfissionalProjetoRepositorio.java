package br.com.chronos.profissionais.consulta.repositorio;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import br.com.chronos.profissionais.consulta.dominio.ProfissionalProjeto;
import br.com.chronos.profissionais.consulta.dominio.ProfissionalProjetoId;

public interface ProfissionalProjetoRepositorio extends JpaRepository<ProfissionalProjeto, ProfissionalProjetoId> {

    @Query("""
            select pp
            from ProfissionalProjeto pp
            join fetch pp.projeto p
            where pp.profissional.id = :profissionalId
            """)
    List<ProfissionalProjeto> buscarPorProfissionalComProjeto(@Param("profissionalId") Integer profissionalId);

    @Query("""
            select pp
            from ProfissionalProjeto pp
            join fetch pp.projeto p
            where pp.profissional.id in :profissionalIds
            """)
    List<ProfissionalProjeto> buscarPorProfissionaisComProjeto(@Param("profissionalIds") List<Integer> profissionalIds);
}