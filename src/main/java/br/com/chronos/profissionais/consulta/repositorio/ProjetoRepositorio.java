package br.com.chronos.profissionais.consulta.repositorio;

import org.springframework.data.jpa.repository.JpaRepository;

import br.com.chronos.profissionais.consulta.dominio.Projeto;

public interface ProjetoRepositorio extends JpaRepository<Projeto, Integer> {
}