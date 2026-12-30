package br.com.vigia.agente;

import java.io.IOException;
import java.io.OutputStream;
import java.net.HttpURLConnection;
import java.net.URI;
import java.nio.charset.StandardCharsets;
import java.util.concurrent.ArrayBlockingQueue;
import java.util.concurrent.BlockingQueue;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicInteger;

public class EnviadorDeEventos {

    private static final int INTERVALO_ENTRE_TENTATIVAS = 5000;

    private static final BlockingQueue<String> FILA = new ArrayBlockingQueue<>(1000);

    /** Os que estao na fila e o que esta sendo enviado agora. */
    private static final AtomicInteger PENDENTES = new AtomicInteger();

    private static volatile Thread threadDeEnvio;

    private static volatile boolean apiFalhou;

    private static volatile String projeto;

    private static String ultimoAviso = "";

    public static void iniciar(String urlDaApi, String token, String nomeDoProjeto) {
        projeto = nomeDoProjeto;
        Thread thread = new Thread(() -> enviarSempre(urlDaApi, token), "vigia-enviador");
        thread.setDaemon(true);
        threadDeEnvio = thread;
        thread.start();
    }

    public static void enfileirar(String biblioteca, String acao, String destino, String chamadoPor,
                                  String codigo) {
        if (threadDeEnvio != null) {
            PENDENTES.incrementAndGet();
            if (!FILA.offer(montarJson(projeto, biblioteca, acao, destino, chamadoPor, codigo))) {
                PENDENTES.decrementAndGet();
            }
        }
    }

    /**
     * Usado quando o sistema esta fechando: sem isso, o que aconteceu por ultimo se perderia.
     * Se a API nao responde, nao vale a pena segurar o fechamento.
     */
    static void esperarEnvio(long limiteEmMilissegundos) {
        long fim = System.nanoTime() + TimeUnit.MILLISECONDS.toNanos(limiteEmMilissegundos);
        try {
            while (PENDENTES.get() > 0 && !apiFalhou && System.nanoTime() < fim) {
                Thread.sleep(10);
            }
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
        int perdidos = PENDENTES.get();
        if (perdidos > 0) {
            System.err.println("[VIGIA] O sistema fechou antes de enviar tudo. Registros perdidos: " + perdidos);
        }
    }

    public static boolean ehThreadDeEnvio() {
        return Thread.currentThread() == threadDeEnvio;
    }

    static String montarJson(String projeto, String biblioteca, String acao, String destino, String chamadoPor,
                             String codigo) {
        return "{\"projeto\":\"" + escapar(projeto)
                + "\",\"biblioteca\":\"" + escapar(biblioteca)
                + "\",\"acao\":\"" + escapar(acao)
                + "\",\"destino\":\"" + escapar(destino)
                + "\",\"chamadoPor\":\"" + escapar(chamadoPor)
                + "\",\"codigo\":\"" + escapar(codigo) + "\"}";
    }

    private static void enviarSempre(String urlDaApi, String token) {
        try {
            while (true) {
                String json = FILA.take();
                while (!enviar(urlDaApi, token, json)) {
                    apiFalhou = true;
                    Thread.sleep(INTERVALO_ENTRE_TENTATIVAS);
                }
                apiFalhou = false;
                PENDENTES.decrementAndGet();
            }
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }

    /** Devolve false quando vale a pena tentar o mesmo evento de novo. */
    private static boolean enviar(String urlDaApi, String token, String json) {
        try {
            int status = postar(urlDaApi, token, json);
            if (status == 201) {
                ultimoAviso = "";
                return true;
            }
            if (status == 400) {
                avisar("A API recusou um evento invalido, que foi descartado");
                return true;
            }
            avisar(status == 401
                    ? "A API recusou o agente. Confira a variavel VIGIA_TOKEN"
                    : "A API respondeu com o codigo " + status + ". Tentando de novo");
        } catch (IOException | IllegalArgumentException e) {
            avisar("Sem acesso a API, tentando de novo: " + e.getMessage());
        }
        return false;
    }

    private static int postar(String urlDaApi, String token, String json) throws IOException {
        HttpURLConnection conexao =
                (HttpURLConnection) URI.create(urlDaApi).toURL().openConnection();
        conexao.setInstanceFollowRedirects(false);
        conexao.setRequestMethod("POST");
        conexao.setRequestProperty("Content-Type", "application/json");
        if (token != null && !token.isBlank()) {
            conexao.setRequestProperty("X-Vigia-Token", token);
        }
        conexao.setConnectTimeout(3000);
        conexao.setReadTimeout(3000);
        conexao.setDoOutput(true);
        try {
            try (OutputStream corpo = conexao.getOutputStream()) {
                corpo.write(json.getBytes(StandardCharsets.UTF_8));
            }
            return conexao.getResponseCode();
        } finally {
            conexao.disconnect();
        }
    }

    /** Mostra cada aviso uma vez so, para nao encher o terminal do sistema observado. */
    private static void avisar(String aviso) {
        if (!aviso.equals(ultimoAviso)) {
            System.err.println("[VIGIA] " + aviso);
            ultimoAviso = aviso;
        }
    }

    private static String escapar(String texto) {
        StringBuilder limpo = new StringBuilder();
        for (char letra : texto.toCharArray()) {
            if (letra == '"' || letra == '\\') {
                limpo.append('\\').append(letra);
            } else {
                limpo.append(Character.isISOControl(letra) ? ' ' : letra);
            }
        }
        return limpo.toString();
    }
}
