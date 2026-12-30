package br.com.vigia.api;

import java.util.Optional;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class AnalisadorDeComportamento {

    private static final Logger LOG = LoggerFactory.getLogger(AnalisadorDeComportamento.class);

    private final ComportamentoRepository repositorio;
    private final boolean aprendendo;

    public AnalisadorDeComportamento(ComportamentoRepository repositorio,
                                     @Value("${vigia.aprendendo}") boolean aprendendo) {
        this.repositorio = repositorio;
        this.aprendendo = aprendendo;
        LOG.info("Modo do Vigia: {}", aprendendo ? "APRENDENDO (nao gera alertas)" : "VIGIANDO");
    }

    public boolean isAprendendo() {
        return aprendendo;
    }

    @Transactional
    public Comportamento analisar(Evento evento) {
        NomeDeBiblioteca biblioteca = NomeDeBiblioteca.separar(evento.biblioteca());

        Optional<Comportamento> conhecido = repositorio.findByBibliotecaAndVersaoAndAcaoAndDestino(
                biblioteca.nome(), biblioteca.versao(), evento.acao(), evento.destino());
        if (conhecido.isPresent()) {
            conhecido.get().repetir();
            return conhecido.get();
        }

        Situacao situacao = ehNormal(biblioteca, evento) ? Situacao.NORMAL : Situacao.ALERTA;
        if (situacao == Situacao.ALERTA) {
            LOG.warn("ALERTA: {} {} fez algo novo: {} em {}",
                    biblioteca.nome(), biblioteca.versao(), evento.acao(), evento.destino());
        }
        return repositorio.save(
                new Comportamento(biblioteca, evento.acao(), evento.destino(), situacao));
    }

    /** Uma versao nova e normal quando faz o mesmo que outra versao ja aprovada fazia. */
    private boolean ehNormal(NomeDeBiblioteca biblioteca, Evento evento) {
        return aprendendo || repositorio.existsByBibliotecaAndAcaoAndDestinoAndSituacao(
                biblioteca.nome(), evento.acao(), evento.destino(), Situacao.NORMAL);
    }

    @Transactional
    public Optional<Comportamento> aprovar(Long id) {
        Optional<Comportamento> comportamento = repositorio.findById(id);
        comportamento.ifPresent(Comportamento::aprovar);
        return comportamento;
    }
}
