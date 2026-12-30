package br.com.vigia.api;

import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.not;
import static org.junit.jupiter.api.Assertions.assertEquals;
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

    @Autowired
    private WebApplicationContext contexto;

    @Autowired
    private ComportamentoRepository repositorio;

    private MockMvc navegador;

    @BeforeEach
    void preparar() {
        navegador = MockMvcBuilders.webAppContextSetup(contexto).build();
    }

    @Test
    void mostraOAlertaComBotaoDeAprovar() throws Exception {
        Comportamento alerta = salvarAlerta("estranho.test:443");

        navegador.perform(get("/"))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("teste-painel 1.0")))
                .andExpect(content().string(containsString("estranho.test:443")))
                .andExpect(content().string(containsString(enderecoDeAprovar(alerta))));
    }

    @Test
    void aprovarTransformaEmNormalEVoltaParaOPainel() throws Exception {
        Comportamento alerta = salvarAlerta("estranho.test:443");

        navegador.perform(post(enderecoDeAprovar(alerta))).andExpect(redirectedUrl("/"));

        assertEquals(Situacao.NORMAL, alerta.getSituacao());
        navegador.perform(get("/"))
                .andExpect(content().string(not(containsString(enderecoDeAprovar(alerta)))));
    }

    @Test
    void aprovarAlertaInexistenteVoltaParaOPainel() throws Exception {
        navegador.perform(post("/painel/alertas/0/aprovar")).andExpect(redirectedUrl("/"));
    }

    @Test
    void naoExecutaCodigoRecebidoDoAgente() throws Exception {
        salvarAlerta("<script>alert(1)</script>");

        navegador.perform(get("/"))
                .andExpect(content().string(not(containsString("<script>"))))
                .andExpect(content().string(containsString("&lt;script&gt;")));
    }

    private Comportamento salvarAlerta(String destino) {
        return repositorio.saveAndFlush(new Comportamento(
                new NomeDeBiblioteca("teste-painel", "1.0"), "CONEXAO", destino, Situacao.ALERTA));
    }

    private String enderecoDeAprovar(Comportamento alerta) {
        return "/painel/alertas/" + alerta.getId() + "/aprovar";
    }
}
