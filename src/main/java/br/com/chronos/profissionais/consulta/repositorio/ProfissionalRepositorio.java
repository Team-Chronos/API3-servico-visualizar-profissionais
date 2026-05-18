package br.com.chronos.profissionais.consulta.repositorio;

import org.springframework.data.jpa.repository.JpaRepository;

import br.com.chronos.profissionais.consulta.dominio.Profissional;

public interface ProfissionalRepositorio extends JpaRepository<Profissional, Integer> {

    boolean existsByEmail(String email);
}