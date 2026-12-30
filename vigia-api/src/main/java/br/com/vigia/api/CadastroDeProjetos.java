package br.com.vigia.api;

import java.util.Optional;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/** Renomeia e apaga projetos, com tudo o que o Vigia sabe sobre eles. */
@Service
public class CadastroDeProjetos {

    private static final Logger LOG = LoggerFactory.getLogger(CadastroDeProjetos.class);

    private final ComportamentoRepository comportamentos;
    private final EventoRepository eventos;
    private final ProjetoRepository projetos;
    private final ApelidoRepository apelidos;

    public CadastroDeProjetos(ComportamentoRepository comportamentos, EventoRepository eventos,
                              ProjetoRepository projetos, ApelidoRepository apelidos) {
        this.comportamentos = comportamentos;
        this.eventos = eventos;
        this.projetos = projetos;
        this.apelidos = apelidos;
    }

    /**
     * Um projeto renomeado continua recebendo os eventos do nome antigo. Sem isso, o agente criaria
     * um projeto novo, no modo aprendendo, e os alertas parariam sem ninguem perceber.
     */
    @Transactional(readOnly = true)
    public Evento corrigirNome(Evento evento) {
        return apelidos.findById(evento.projeto())
                .map(apelido -> evento.noProjeto(apelido.getProjeto())).orElse(evento);
    }

    /** Devolve o motivo da recusa, ou vazio se deu certo. */
    @Transactional
    public Optional<String> renomear(String atual, String pedido) {
        String novo = pedido.strip();
        if (!comportamentos.existsByProjeto(atual)) {
            return Optional.of("Esse projeto não existe mais.");
        }
        if (novo.isEmpty() || novo.length() > Projeto.TAMANHO_DO_NOME || !novo.matches("\\P{Cntrl}*")) {
            return Optional.of("Escolha um nome de 1 a " + Projeto.TAMANHO_DO_NOME + " letras.");
        }
        if (novo.equals(atual)) {
            return Optional.of("O projeto já tem esse nome.");
        }
        if (comportamentos.existsByProjeto(novo) || pertenceAOutro(novo, atual)) {
            return Optional.of("Já existe um projeto com o nome " + novo + ".");
        }

        boolean temModo = projetos.existsById(atual);
        if (temModo) {
            projetos.save(new Projeto(novo, projetos.findById(atual).orElseThrow().isAprendendo()));
            projetos.deleteById(atual);
        }
        comportamentos.renomearProjeto(atual, novo);
        eventos.renomearProjeto(atual, novo);

        apelidos.renomearProjeto(atual, novo);
        apelidos.deleteById(novo);
        // "sem-nome" junta todos os agentes sem projeto: nao pode virar o nome antigo de um so
        if (!atual.equals(Projeto.SEM_NOME)) {
            apelidos.save(new Apelido(atual, novo));
        }
        LOG.info("Projeto {} agora se chama {}", atual, novo);
        return Optional.empty();
    }

    private boolean pertenceAOutro(String nome, String projeto) {
        return apelidos.findById(nome).filter(apelido -> !apelido.getProjeto().equals(projeto)).isPresent();
    }

    @Transactional
    public boolean apagar(String projeto) {
        if (!comportamentos.existsByProjeto(projeto)) {
            return false;
        }
        comportamentos.apagarProjeto(projeto);
        eventos.apagarProjeto(projeto);
        apelidos.apagarProjeto(projeto);
        projetos.deleteById(projeto);
        LOG.info("Projeto {} apagado", projeto);
        return true;
    }
}
