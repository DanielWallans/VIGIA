package br.com.vigia.api;

import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.not;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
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
class LigarControllerTests {

    @Autowired
    private WebApplicationContext contexto;
    @Autowired
    private ComportamentoRepository repositorio;

    private MockMvc navegador;

    @BeforeEach
    void preparar() {
        navegador = MockMvcBuilders.webAppContextSetup(contexto).apply(springSecurity())
                .defaultRequest(get("/").with(user("admin"))).build();
    }

    @Test
    void entregaALinhaProntaComONomeSimplificado() throws Exception {
        navegador.perform(get("/ligar")).andExpect(content().string(not(containsString("-javaagent"))));
        navegador.perform(get("/ligar").param("nome", "Padaria do João"))
                .andExpect(content().string(containsString("-javaagent:C:\\vigia\\vigia-agente.jar="
                        + "http://localhost/eventos -Dvigia.projeto=padaria-do-joao")));
    }

    @Test
    void iniciadorAbreOArquivoEscolhido() throws Exception {
        navegador.perform(get("/ligar/iniciador").param("nome", "loja").param("arquivo", "run.bat"))
                .andExpect(content().string(containsString("call \"%~dp0run.bat\"\r\n")))
                .andExpect(content().string(containsString("cd /d \"%~dp0\"\r\n")));
        navegador.perform(get("/ligar/iniciador").param("nome", "loja").param("arquivo", "loja 1.0.jar"))
                .andExpect(content().string(containsString("java -jar \"%~dp0loja 1.0.jar\"\r\n")));
    }

    @Test
    void iniciadorNaoAceitaComandos() throws Exception {
        for (String arquivo : new String[] {"run.bat & calc.bat", "%TEMP%.bat", "..\\run.bat", "a\".bat", "calc", "a\n.bat"}) {
            assertFalse(LigacaoDeProjeto.aceita(arquivo), arquivo);
            navegador.perform(get("/ligar/iniciador").param("nome", "loja").param("arquivo", arquivo))
                    .andExpect(status().isBadRequest());
        }
        assertTrue(LigacaoDeProjeto.aceita("meu-sistema_2.cmd"));
        assertEquals("a-calc-b", LigacaoDeProjeto.simplificar("a\" & calc %b%"));
        assertEquals("", LigacaoDeProjeto.simplificar(" ... "));
    }

    @Test
    void renomeiaEApagaPelaPagina() throws Exception {
        repositorio.saveAndFlush(new Comportamento(new NomeDeBiblioteca("teste-lib", "1.0"),
                new Evento("teste-loja", "teste-lib-1.0.jar", "CONEXAO", "a.test:1", "", ""), Situacao.NORMAL));

        navegador.perform(get("/ajustes?projeto=teste-loja")).andExpect(status().isOk());
        navegador.perform(post("/ajustes/renomear").param("projeto", "teste-loja").param("nome", " ").with(csrf()))
                .andExpect(redirectedUrl("/ajustes?projeto=teste-loja"));
        navegador.perform(post("/ajustes/renomear").param("projeto", "teste-loja").param("nome", "teste-nova").with(csrf()))
                .andExpect(redirectedUrl("/?projeto=teste-nova"));
        navegador.perform(post("/ajustes/apagar").param("projeto", "teste-nova")).andExpect(status().isForbidden());
        navegador.perform(post("/ajustes/apagar").param("projeto", "teste-nova").with(csrf()))
                .andExpect(redirectedUrl("/"));
        navegador.perform(get("/ajustes?projeto=teste-nova")).andExpect(redirectedUrl("/"));
    }
}
