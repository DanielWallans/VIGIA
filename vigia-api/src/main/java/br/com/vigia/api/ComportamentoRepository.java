package br.com.vigia.api;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;

public interface ComportamentoRepository extends JpaRepository<Comportamento, Long> {

    Optional<Comportamento> findByProjetoAndBibliotecaAndVersaoAndAcaoAndDestino(
            String projeto, String biblioteca, String versao, String acao, String destino);

    boolean existsByProjetoAndBibliotecaAndAcaoAndDestinoAndSituacao(
            String projeto, String biblioteca, String acao, String destino, Situacao situacao);

    boolean existsByProjeto(String projeto);

    List<Comportamento> findAllByOrderByProjetoAscBibliotecaAscIdAsc();

    List<Comportamento> findBySituacaoOrderByIdDesc(Situacao situacao);

    List<Comportamento> findByProjetoOrderByBibliotecaAscIdAsc(String projeto);

    List<Comportamento> findByProjetoAndSituacaoOrderByIdDesc(String projeto, Situacao situacao);

    @Query("""
            select new br.com.vigia.api.ResumoDoProjeto(c.projeto,
                count(case when c.situacao = br.com.vigia.api.Situacao.ALERTA then 1 end), max(c.ultimaVez))
            from Comportamento c group by c.projeto order by c.projeto""")
    List<ResumoDoProjeto> resumirProjetos();

    @Modifying(flushAutomatically = true, clearAutomatically = true)
    @Query("update Comportamento e set e.projeto = :novo where e.projeto = :atual")
    void renomearProjeto(String atual, String novo);

    @Modifying(flushAutomatically = true, clearAutomatically = true)
    @Query("delete from Comportamento e where e.projeto = :projeto")
    void apagarProjeto(String projeto);
}
