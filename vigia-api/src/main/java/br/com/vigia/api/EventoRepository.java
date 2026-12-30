package br.com.vigia.api;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;

public interface EventoRepository extends JpaRepository<EventoSalvo, Long> {

    List<EventoSalvo> findAllByOrderByIdDesc();

    @Modifying(flushAutomatically = true, clearAutomatically = true)
    @Query("update EventoSalvo e set e.projeto = :novo where e.projeto = :atual")
    void renomearProjeto(String atual, String novo);

    @Modifying(flushAutomatically = true, clearAutomatically = true)
    @Query("delete from EventoSalvo e where e.projeto = :projeto")
    void apagarProjeto(String projeto);
}
