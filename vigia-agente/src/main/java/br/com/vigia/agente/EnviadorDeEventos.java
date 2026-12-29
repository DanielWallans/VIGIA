package br.com.vigia.agente;

import java.io.IOException;
import java.io.OutputStream;
import java.net.HttpURLConnection;
import java.net.URI;
import java.nio.charset.StandardCharsets;
import java.util.concurrent.ArrayBlockingQueue;
import java.util.concurrent.BlockingQueue;

public class EnviadorDeEventos {

    private static final BlockingQueue<String> FILA = new ArrayBlockingQueue<>(1000);

    private static volatile Thread threadDeEnvio;

    public static void iniciar(String urlDaApi) {
        Thread thread = new Thread(() -> enviarSempre(urlDaApi), "vigia-enviador");
        thread.setDaemon(true);
        threadDeEnvio = thread;
        thread.start();
    }

    public static void enfileirar(String biblioteca, String acao, String destino) {
        if (threadDeEnvio == null) {
            return;
        }
        String json = """
                {"biblioteca":"%s","acao":"%s","destino":"%s"}
                """.formatted(escapar(biblioteca), escapar(acao), escapar(destino));
        FILA.offer(json);
    }

    public static boolean ehThreadDeEnvio() {
        return Thread.currentThread() == threadDeEnvio;
    }

    private static void enviarSempre(String urlDaApi) {
        try {
            while (true) {
                String json = FILA.take();
                while (!enviar(urlDaApi, json)) {
                    Thread.sleep(5000);
                }
            }
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }

    private static boolean enviar(String urlDaApi, String json) {
        try {
            HttpURLConnection conexao =
                    (HttpURLConnection) URI.create(urlDaApi).toURL().openConnection();
            conexao.setRequestMethod("POST");
            conexao.setRequestProperty("Content-Type", "application/json");
            conexao.setConnectTimeout(3000);
            conexao.setReadTimeout(3000);
            conexao.setDoOutput(true);

            try (OutputStream corpo = conexao.getOutputStream()) {
                corpo.write(json.getBytes(StandardCharsets.UTF_8));
            }

            int status = conexao.getResponseCode();
            conexao.disconnect();
            return status == 201;
        } catch (IOException e) {
            System.err.println("[VIGIA] API indisponivel, tentando de novo: " + e.getMessage());
            return false;
        }
    }

    private static String escapar(String texto) {
        return texto.replace("\\", "\\\\").replace("\"", "\\\"");
    }
}