package br.com.vigia.api;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

public interface ComportamentoRepository extends JpaRepository<Comportamento, Long> {

    Optional<Comportamento> findByBibliotecaAndVersaoAndAcaoAndDestino(
            String biblioteca, String versao, String acao, String destino);

    boolean existsByBibliotecaAndAcaoAndDestinoAndSituacao(
            String biblioteca, String acao, String destino, Situacao situacao);

    List<Comportamento> findAllByOrderByBibliotecaAscIdAsc();

    List<Comportamento> findBySituacaoOrderByIdDesc(Situacao situacao);
}
