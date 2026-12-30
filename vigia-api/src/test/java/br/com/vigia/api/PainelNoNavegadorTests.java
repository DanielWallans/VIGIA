package br.com.vigia.api;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.net.CookieManager;
import java.net.URI;
import java.net.URLEncoder;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpRequest.BodyPublishers;
import java.net.http.HttpResponse;
import java.net.http.HttpResponse.BodyHandlers;
import java.nio.charset.StandardCharsets;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.context.SpringBootTest.WebEnvironment;

/** Percorre o painel no servidor de verdade, com cookies, como um navegador faria. */
@SpringBootTest(webEnvironment = WebEnvironment.RANDOM_PORT,
        properties = "spring.security.user.password=senha-de-teste")
class PainelNoNavegadorTests {

    private static final Pattern CSRF = Pattern.compile("name=\"_csrf\" value=\"([^\"]+)\"");

    @Value("${local.server.port}")
    private int porta;

    private HttpClient navegador;

    @BeforeEach
    void abrir() {
        navegador = HttpClient.newBuilder()
                .cookieHandler(new CookieManager())
                .followRedirects(HttpClient.Redirect.NORMAL).build();
    }

    @AfterEach
    void fechar() {
        navegador.close();
    }

    @Test
    void semLoginVaiParaATelaDeEntrada() throws Exception {
        assertEquals("/entrar", visitar("/").uri().getPath());
    }

    @Test
    void senhaErradaNaoEntra() throws Exception {
        HttpResponse<String> pagina = entrar("errada");

        assertEquals("/entrar", pagina.uri().getPath());
        assertTrue(pagina.body().contains("Usuário ou senha incorretos."));
    }

    @Test
    void entraEAprovaSemSairDoPainel() throws Exception {
        HttpResponse<String> painel = entrar("senha-de-teste");
        assertEquals("/", painel.uri().getPath());

        HttpResponse<String> depois = enviar("/painel/alertas/0/aprovar", painel, "");

        assertEquals(200, depois.statusCode());
        assertEquals("/", depois.uri().getPath());
        assertTrue(depois.body().contains("Esse alerta não existe mais."));
    }

    @Test
    void sairMostraAConfirmacao() throws Exception {
        HttpResponse<String> depois = enviar("/sair", entrar("senha-de-teste"), "");

        assertTrue(depois.body().contains("Você saiu do painel."));
        assertEquals("/entrar", visitar("/").uri().getPath());
    }

    @Test
    void entrarDeNovoPorUmaTelaAntigaVaiParaOPainel() throws Exception {
        HttpResponse<String> telaAntiga = visitar("/entrar");
        enviar("/entrar", telaAntiga, "&username=admin&password=senha-de-teste");

        HttpResponse<String> depois = enviar("/entrar", telaAntiga, "&username=admin&password=senha-de-teste");

        assertEquals(200, depois.statusCode());
        assertEquals("/", depois.uri().getPath());
    }

    @Test
    void telaDeLoginVencidaPedeParaEntrarDeNovo() throws Exception {
        HttpResponse<String> telaAntiga = visitar("/entrar");
        fechar();
        abrir();

        HttpResponse<String> depois = enviar("/entrar", telaAntiga, "&username=admin&password=senha-de-teste");

        assertEquals("/entrar", depois.uri().getPath());
        assertTrue(depois.body().contains("Entre de novo."));
    }

    private HttpResponse<String> entrar(String senha) throws Exception {
        return enviar("/entrar", visitar("/entrar"), "&username=admin&password=" + senha);
    }

    private HttpResponse<String> visitar(String caminho) throws Exception {
        return navegador.send(HttpRequest.newBuilder(endereco(caminho))
                .header("Accept", "text/html").build(), BodyHandlers.ofString());
    }

    private HttpResponse<String> enviar(String caminho, HttpResponse<String> pagina, String campos)
            throws Exception {
        Matcher csrf = CSRF.matcher(pagina.body());
        assertTrue(csrf.find(), "a pagina deveria ter o codigo CSRF");
        String corpo = "_csrf=" + URLEncoder.encode(csrf.group(1), StandardCharsets.UTF_8) + campos;
        return navegador.send(HttpRequest.newBuilder(endereco(caminho))
                .header("Accept", "text/html")
                .header("Content-Type", "application/x-www-form-urlencoded")
                .POST(BodyPublishers.ofString(corpo)).build(), BodyHandlers.ofString());
    }

    private URI endereco(String caminho) {
        return URI.create("http://localhost:" + porta + caminho);
    }
}
