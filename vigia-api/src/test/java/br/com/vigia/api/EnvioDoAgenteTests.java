package br.com.vigia.api;

import static org.springframework.security.test.web.servlet.setup.SecurityMockMvcConfigurers.springSecurity;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.TestPropertySource;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.request.MockHttpServletRequestBuilder;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.context.WebApplicationContext;

@SpringBootTest(properties = "vigia.token=")
@Transactional
class EnvioDoAgenteTests {

    private static final String VALIDO =
            "{\"biblioteca\":\"teste-1.0.jar\",\"acao\":\"COMANDO\",\"destino\":\"cmd.exe\"}";

    @Autowired
    private WebApplicationContext contexto;

    private MockMvc api;

    @BeforeEach
    void preparar() {
        api = MockMvcBuilders.webAppContextSetup(contexto).apply(springSecurity()).build();
    }

    @Test
    void semTokenAceitaSoEsteComputador() throws Exception {
        api.perform(evento(VALIDO)).andExpect(status().isCreated());
        api.perform(evento(VALIDO).with(pedido -> {
            pedido.setRemoteAddr("192.168.0.50");
            return pedido;
        })).andExpect(status().isUnauthorized());
    }

    @Test
    void recusaEventoIncompletoOuComQuebraDeLinha() throws Exception {
        api.perform(evento("{\"acao\":\"CONEXAO\"}")).andExpect(status().isBadRequest());
        api.perform(evento(VALIDO.replace("cmd.exe", "cmd.exe\\nALERTA falso")))
                .andExpect(status().isBadRequest());
    }

    @Test
    void dadosExigemLogin() throws Exception {
        api.perform(get("/alertas")).andExpect(status().is4xxClientError());
    }

    @Nested
    @TestPropertySource(properties = "vigia.token=chave-de-teste")
    class ComToken {

        @Test
        void exigeOTokenCerto() throws Exception {
            api.perform(evento(VALIDO)).andExpect(status().isUnauthorized());
            api.perform(evento(VALIDO).header("X-Vigia-Token", "errado")).andExpect(status().isUnauthorized());
            api.perform(evento(VALIDO).header("X-Vigia-Token", "chave-de-teste")).andExpect(status().isCreated());
        }
    }

    private static MockHttpServletRequestBuilder evento(String json) {
        return post("/eventos").contentType(MediaType.APPLICATION_JSON).content(json);
    }
}
