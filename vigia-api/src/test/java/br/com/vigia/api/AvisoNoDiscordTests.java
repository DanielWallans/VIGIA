package br.com.vigia.api;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.net.InetAddress;
import java.net.InetSocketAddress;
import java.nio.charset.StandardCharsets;
import java.util.concurrent.ArrayBlockingQueue;
import java.util.concurrent.BlockingQueue;
import java.util.concurrent.TimeUnit;

import com.sun.net.httpserver.HttpServer;

import org.junit.jupiter.api.Test;

class AvisoNoDiscordTests {

    @Test
    void enviaOAlertaSemPermitirMencoes() throws Exception {
        BlockingQueue<String> recebidos = new ArrayBlockingQueue<>(1);
        HttpServer discord = HttpServer.create(new InetSocketAddress(InetAddress.getLoopbackAddress(), 0), 0);
        discord.createContext("/aviso", troca -> {
            recebidos.add(new String(troca.getRequestBody().readAllBytes(), StandardCharsets.UTF_8));
            troca.sendResponseHeaders(204, -1);
            troca.close();
        });
        discord.start();
        AvisoNoDiscord aviso = new AvisoNoDiscord("http://127.0.0.1:" + discord.getAddress().getPort() + "/aviso");
        try {
            aviso.aoCriarAlerta(new AlertaCriado("loja", "lib-pdf 2.2", "conectou em", "estranho.test:443", "", ""));

            String corpo = recebidos.poll(10, TimeUnit.SECONDS);
            assertNotNull(corpo, "o aviso deveria ter chegado");
            assertTrue(corpo.contains("`lib-pdf 2.2` conectou em `estranho.test:443`"), corpo);
            assertTrue(corpo.contains("\"allowed_mentions\":{\"parse\":[]}"), corpo);
        } finally {
            aviso.encerrar();
            discord.stop(0);
        }
    }

    @Test
    void nomeNaoEscapaDaFormatacao() {
        assertEquals("Comportamento novo em `loja`: `a'b 1` executou `cmd`\nChamado por: `loja.jar`\nFeito em: `loja.App.main, linha 3`",
                AvisoNoDiscord.montarTexto(new AlertaCriado("loja", "a`b 1", "executou", "cmd", "loja.jar", "loja.App.main, linha 3")));
    }
}
