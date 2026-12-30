package br.com.vigia.api;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.transaction.annotation.Transactional;

/** O @Transactional desfaz tudo no fim de cada teste, sem sujar o banco. */
@SpringBootTest
@Transactional
class AnalisadorDeComportamentoTests {

    @Autowired
    private ComportamentoRepository repositorio;

    @Autowired
    private ProjetoRepository projetos;

    private AnalisadorDeComportamento aprendendo;
    private AnalisadorDeComportamento vigiando;

    @BeforeEach
    void preparar() {
        aprendendo = new AnalisadorDeComportamento(repositorio, aviso -> { }, new ModoDoProjeto(projetos, true));
        vigiando = new AnalisadorDeComportamento(repositorio, aviso -> { }, new ModoDoProjeto(projetos, false));
        aprendendo.analisar(conexao("teste-lib-1.0.jar", "normal.test:443"));
    }

    @Test
    void repeticaoSoAumentaOContador() {
        Comportamento repetido = vigiando.analisar(conexao("teste-lib-1.0.jar", "normal.test:443"));

        assertEquals(Situacao.NORMAL, repetido.getSituacao());
        assertEquals(2, repetido.getVezes());
    }

    @Test
    void versaoNovaComOMesmoComportamentoENormal() {
        Comportamento atualizada = vigiando.analisar(conexao("teste-lib-2.0.jar", "normal.test:443"));

        assertEquals(Situacao.NORMAL, atualizada.getSituacao());
    }

    @Test
    void versaoNovaComDestinoNovoGeraAlerta() {
        Comportamento suspeito = vigiando.analisar(conexao("teste-lib-2.0.jar", "estranho.test:443"));

        assertEquals(Situacao.ALERTA, suspeito.getSituacao());
    }

    @Test
    void bibliotecaNuncaVistaGeraAlerta() {
        Comportamento suspeito = vigiando.analisar(conexao("teste-outra-1.0.jar", "normal.test:443"));

        assertEquals(Situacao.ALERTA, suspeito.getSituacao());
    }

    @Test
    void alertaSoViraNormalDepoisDeAprovado() {
        Comportamento suspeito = vigiando.analisar(conexao("teste-lib-2.0.jar", "estranho.test:443"));
        assertEquals(Situacao.ALERTA,
                vigiando.analisar(conexao("teste-lib-2.1.jar", "estranho.test:443")).getSituacao());

        vigiando.aprovar(suspeito.getId());

        assertEquals(Situacao.NORMAL,
                vigiando.analisar(conexao("teste-lib-2.2.jar", "estranho.test:443")).getSituacao());
    }

    @Test
    void oNormalDeUmProjetoNaoValeParaOutro() {
        Comportamento suspeito = vigiando.analisar(
                new Evento("teste-estoque", "teste-lib-1.0.jar", "CONEXAO", "normal.test:443", "", ""));

        assertEquals(Situacao.ALERTA, suspeito.getSituacao());
        assertEquals(1, suspeito.getVezes());
    }

    @Test
    void oModoEscolhidoNoPainelValeSoParaAqueleProjeto() {
        new ModoDoProjeto(projetos, true).mudar("teste-loja", false);

        assertEquals(Situacao.ALERTA,
                aprendendo.analisar(conexao("teste-outra-1.0.jar", "novo.test:443")).getSituacao());
        assertEquals(Situacao.NORMAL, aprendendo.analisar(
                new Evento("teste-estoque", "teste-outra-1.0.jar", "CONEXAO", "novo.test:443", "", "")).getSituacao());
    }

    @Test
    void agenteAntigoFicaNoProjetoSemNome() {
        assertEquals("sem-nome", new Evento(null, "a.jar", "CONEXAO", "b:1", "", "").projeto());
    }

    private Evento conexao(String biblioteca, String destino) {
        return new Evento("teste-loja", biblioteca, "CONEXAO", destino, "", "");
    }
}
