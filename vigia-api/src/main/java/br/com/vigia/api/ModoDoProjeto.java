package br.com.vigia.api;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

/** Diz se um projeto esta aprendendo ou vigiando, e guarda a troca feita no painel. */
@Service
public class ModoDoProjeto {

    private static final Logger LOG = LoggerFactory.getLogger(ModoDoProjeto.class);

    private final ProjetoRepository projetos;
    private final boolean modoInicial;

    public ModoDoProjeto(ProjetoRepository projetos, @Value("${vigia.aprendendo}") boolean modoInicial) {
        this.projetos = projetos;
        this.modoInicial = modoInicial;
        LOG.info("Modo dos projetos sem escolha no painel: {}", descrever(modoInicial));
    }

    public boolean estaAprendendo(String projeto) {
        return projeto == null ? modoInicial
                : projetos.findById(projeto).map(Projeto::isAprendendo).orElse(modoInicial);
    }

    public void mudar(String projeto, boolean aprendendo) {
        projetos.save(new Projeto(projeto, aprendendo));
        LOG.info("Modo do projeto {}: {}", projeto, descrever(aprendendo));
    }

    private static String descrever(boolean aprendendo) {
        return aprendendo ? "APRENDENDO (nao gera alertas)" : "VIGIANDO";
    }
}
