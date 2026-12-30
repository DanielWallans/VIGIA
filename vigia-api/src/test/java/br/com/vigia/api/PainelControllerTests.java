package br.com.vigia.api;

import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.not;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.user;
import static org.springframework.security.test.web.servlet.setup.SecurityMockMvcConfigurers.springSecurity;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.redirectedUrl;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.context.WebApplicationContext;

@SpringBootTest
@Transactional
class PainelControllerTests {

    private static final String PAINEL = "/?projeto=teste-loja";

    @Autowired
    private WebApplicationContext contexto;

    @Autowired
    private ComportamentoRepository repositorio;

    private MockMvc navegador;

    @BeforeEach
    void preparar() {
        navegador = MockMvcBuilders.webAppContextSetup(contexto)
                .apply(springSecurity())
                .defaultRequest(get("/").with(user("admin")))
                .build();
    }

    @Test
    void mostraOAlertaComBotaoDeAprovar() throws Exception {
        Comportamento alerta = salvarAlerta("estranho.test:443");

        navegador.perform(get(PAINEL))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("teste-painel 1.0")))
                .andExpect(content().string(containsString("estranho.test:443")))
                .andExpect(content().string(containsString("Chamado por: loja-1.0.jar")))
                .andExpect(content().string(containsString("loja.App.main, linha 3")))
                .andExpect(content().string(containsString("Visto em 1 execução do sistema.")))
                .andExpect(content().string(containsString(enderecoDeAprovar(alerta))));
    }

    @Test
    void aprovarTransformaEmNormalEVoltaParaOPainel() throws Exception {
        Comportamento alerta = salvarAlerta("estranho.test:443");

        navegador.perform(post(enderecoDeAprovar(alerta)).param("projeto", "teste-loja").with(csrf()))
                .andExpect(redirectedUrl(PAINEL));

        assertEquals(Situacao.NORMAL, alerta.getSituacao());
        navegador.perform(get(PAINEL))
                .andExpect(content().string(not(containsString(enderecoDeAprovar(alerta)))));
    }

    @Test
    void aprovarAlertaInexistenteVoltaParaOPainel() throws Exception {
        navegador.perform(post("/painel/alertas/0/aprovar").with(csrf())).andExpect(redirectedUrl("/"));
    }

    @Test
    void naoExecutaCodigoRecebidoDoAgente() throws Exception {
        salvarAlerta("<script>alert(1)</script>");

        navegador.perform(get(PAINEL))
                .andExpect(content().string(not(containsString("<script>"))))
                .andExpect(content().string(containsString("&lt;script&gt;")));
    }

    @Test
    void naoMostraOAlertaDeUmProjetoNoOutro() throws Exception {
        salvarAlerta("estranho.test:443");
        repositorio.saveAndFlush(new Comportamento(new NomeDeBiblioteca("teste-outra", "1.0"),
                new Evento("teste-estoque", "teste-outra-1.0.jar", "CONEXAO", "banco.test:5432", "", ""), Situacao.NORMAL));

        navegador.perform(get("/?projeto=teste-estoque"))
                .andExpect(content().string(containsString("banco.test:5432")))
                .andExpect(content().string(not(containsString("estranho.test:443"))))
                .andExpect(content().string(containsString("href=\"/?projeto=teste-loja\"")));
    }

    @Test
    void oBotaoTrocaOModoDoProjeto() throws Exception {
        salvarAlerta("estranho.test:443");

        navegador.perform(post("/painel/modo").param("projeto", "teste-loja").param("aprendendo", "false").with(csrf()))
                .andExpect(redirectedUrl(PAINEL));
        navegador.perform(get(PAINEL)).andExpect(content().string(containsString("data-modo=\"vigiando\"")));

        navegador.perform(post("/painel/modo").param("projeto", "teste-loja").param("aprendendo", "true").with(csrf()))
                .andExpect(redirectedUrl(PAINEL));
        navegador.perform(get(PAINEL)).andExpect(content().string(containsString("data-modo=\"aprendendo\"")));
    }

    @Test
    void naoTrocaOModoDeUmProjetoInexistente() throws Exception {
        navegador.perform(post("/painel/modo").param("projeto", "teste-nenhum").param("aprendendo", "false").with(csrf()))
                .andExpect(redirectedUrl("/"));
    }

    private Comportamento salvarAlerta(String destino) {
        return repositorio.saveAndFlush(new Comportamento(
                new NomeDeBiblioteca("teste-painel", "1.0"),
                new Evento("teste-loja", "teste-painel-1.0.jar", "CONEXAO", destino, "loja-1.0.jar",
                        "loja.App.main, linha 3"), Situacao.ALERTA));
    }

    private String enderecoDeAprovar(Comportamento alerta) {
        return "/painel/alertas/" + alerta.getId() + "/aprovar";
    }
}
