package br.com.vigia.api;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

public interface EventoRepository extends JpaRepository<EventoSalvo, Long> {

    List<EventoSalvo> findAllByOrderByIdDesc();
}
