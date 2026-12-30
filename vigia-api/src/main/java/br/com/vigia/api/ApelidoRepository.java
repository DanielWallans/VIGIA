package br.com.vigia.api;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;

public interface ApelidoRepository extends JpaRepository<Apelido, String> {

    @Modifying(flushAutomatically = true, clearAutomatically = true)
    @Query("update Apelido a set a.projeto = :novo where a.projeto = :atual")
    void renomearProjeto(String atual, String novo);

    @Modifying(flushAutomatically = true, clearAutomatically = true)
    @Query("delete from Apelido a where a.projeto = :projeto")
    void apagarProjeto(String projeto);
}
