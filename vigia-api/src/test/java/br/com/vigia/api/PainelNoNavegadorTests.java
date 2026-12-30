package br.com.vigia.api;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpRequest.BodyPublishers;
import java.net.http.HttpResponse;
import java.net.http.HttpResponse.BodyHandlers;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.context.SpringBootTest.WebEnvironment;

/** Usa o servidor de verdade: o id da sessao no endereco fazia o painel dar 404 apos aprovar. */
@SpringBootTest(webEnvironment = WebEnvironment.RANDOM_PORT)
class PainelNoNavegadorTests {

    @Value("${local.server.port}")
    private int porta;

    @Test
    void primeiroCliqueEmAprovarVoltaParaOPainel() throws Exception {
        try (HttpClient navegador = HttpClient.newBuilder()
                .followRedirects(HttpClient.Redirect.NORMAL).build()) {
            HttpRequest clique = HttpRequest.newBuilder(
                            URI.create("http://localhost:" + porta + "/painel/alertas/0/aprovar"))
                    .POST(BodyPublishers.noBody()).build();

            HttpResponse<String> pagina = navegador.send(clique, BodyHandlers.ofString());

            assertEquals(200, pagina.statusCode());
            assertEquals("/", pagina.uri().getPath());
        }
    }
}
