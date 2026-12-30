package br.com.vigia.agente;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.net.InetAddress;
import java.net.InetSocketAddress;
import java.util.concurrent.atomic.AtomicInteger;

import com.sun.net.httpserver.HttpServer;

import org.junit.jupiter.api.Test;

class EnviadorDeEventosTests {

    @Test
    void escapaBarrasAspasEQuebrasDeLinha() {
        String json = EnviadorDeEventos.montarJson("loja", "lib.jar", "COMANDO", "C:\\a \"b\"\nc", "", "loja.App.main, linha 3");

        assertEquals("{\"projeto\":\"loja\",\"biblioteca\":\"lib.jar\",\"acao\":\"COMANDO\","
                + "\"destino\":\"C:\\\\a \\\"b\\\" c\",\"chamadoPor\":\"\",\"codigo\":\"loja.App.main, linha 3\"}", json);
    }

    @Test
    void esperaTudoSerEnviadoAntesDeFechar() throws Exception {
        AtomicInteger recebidos = new AtomicInteger();
        HttpServer api = HttpServer.create(new InetSocketAddress(InetAddress.getLoopbackAddress(), 0), 0);
        api.createContext("/eventos", troca -> {
            troca.getRequestBody().readAllBytes();
            pausar(50);
            recebidos.incrementAndGet();
            troca.sendResponseHeaders(201, -1);
            troca.close();
        });
        api.start();
        try {
            EnviadorDeEventos.iniciar("http://127.0.0.1:" + api.getAddress().getPort() + "/eventos", null, "loja");
            for (int i = 0; i < 5; i++) {
                EnviadorDeEventos.enfileirar("a.jar", "CONEXAO", "b:" + i, "", "");
            }
            EnviadorDeEventos.esperarEnvio(10_000);
            assertEquals(5, recebidos.get());
        } finally {
            api.stop(0);
        }
    }

    private static void pausar(long milissegundos) {
        try {
            Thread.sleep(milissegundos);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }
}
