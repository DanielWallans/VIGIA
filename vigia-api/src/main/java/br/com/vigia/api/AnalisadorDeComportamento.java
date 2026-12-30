package br.com.vigia.api;

import java.util.Optional;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class AnalisadorDeComportamento {

    private static final Logger LOG = LoggerFactory.getLogger(AnalisadorDeComportamento.class);

    private final ComportamentoRepository repositorio;
    private final ApplicationEventPublisher avisos;
    private final ModoDoProjeto modo;

    public AnalisadorDeComportamento(ComportamentoRepository repositorio, ApplicationEventPublisher avisos,
                                     ModoDoProjeto modo) {
        this.repositorio = repositorio;
        this.avisos = avisos;
        this.modo = modo;
    }

    @Transactional
    public Comportamento analisar(Evento evento) {
        NomeDeBiblioteca biblioteca = NomeDeBiblioteca.separar(evento.biblioteca());

        Optional<Comportamento> conhecido = repositorio.findByProjetoAndBibliotecaAndVersaoAndAcaoAndDestino(
                evento.projeto(), biblioteca.nome(), biblioteca.versao(), evento.acao(), evento.destino());
        if (conhecido.isPresent()) {
            conhecido.get().repetir();
            return conhecido.get();
        }

        Situacao situacao = ehNormal(biblioteca, evento) ? Situacao.NORMAL : Situacao.ALERTA;
        Comportamento novo = repositorio.save(new Comportamento(biblioteca, evento, situacao));
        if (situacao == Situacao.ALERTA) {
            LOG.warn("ALERTA em {}: {} {} fez algo novo: {} {}",
                    novo.getProjeto(), novo.getBiblioteca(), novo.getVersao(), novo.descreverAcao(), novo.getDestino());
            avisos.publishEvent(AlertaCriado.de(novo));
        }
        return novo;
    }

    /** Uma versao nova e normal quando faz o mesmo que outra versao ja aprovada fazia no mesmo projeto. */
    private boolean ehNormal(NomeDeBiblioteca biblioteca, Evento evento) {
        return modo.estaAprendendo(evento.projeto())
                || repositorio.existsByProjetoAndBibliotecaAndAcaoAndDestinoAndSituacao(
                evento.projeto(), biblioteca.nome(), evento.acao(), evento.destino(), Situacao.NORMAL);
    }

    @Transactional
    public Optional<Comportamento> aprovar(Long id) {
        Optional<Comportamento> comportamento = repositorio.findById(id);
        comportamento.ifPresent(Comportamento::aprovar);
        return comportamento;
    }
}
