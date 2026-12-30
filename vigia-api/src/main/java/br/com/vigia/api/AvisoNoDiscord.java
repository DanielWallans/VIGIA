package br.com.vigia.api;

import java.net.URI;
import java.time.Duration;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ArrayBlockingQueue;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.ThreadPoolExecutor;
import java.util.concurrent.TimeUnit;

import jakarta.annotation.PreDestroy;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.MediaType;
import org.springframework.http.client.SimpleClientHttpRequestFactory;
import org.springframework.stereotype.Component;
import org.springframework.transaction.event.TransactionalEventListener;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientResponseException;

/** Manda cada alerta novo para um canal do Discord, se houver um endereco configurado. */
@Component
public class AvisoNoDiscord {

    private static final Logger LOG = LoggerFactory.getLogger(AvisoNoDiscord.class);
    private static final int LIMITE_POR_CAMPO = 500;

    private final String endereco;
    private final RestClient discord;

    // Fila propria: um Discord lento nao pode atrasar a resposta para o agente
    private final ExecutorService fila = new ThreadPoolExecutor(1, 1, 0, TimeUnit.SECONDS,
            new ArrayBlockingQueue<>(200), Thread.ofPlatform().name("vigia-discord").daemon().factory(),
            (tarefa, executor) -> LOG.warn("Muitos avisos de uma vez: um aviso do Discord foi descartado"));

    public AvisoNoDiscord(@Value("${vigia.discord}") String endereco) {
        this.endereco = endereco.trim();
        SimpleClientHttpRequestFactory conexao = new SimpleClientHttpRequestFactory();
        conexao.setConnectTimeout(Duration.ofSeconds(5));
        conexao.setReadTimeout(Duration.ofSeconds(5));
        this.discord = RestClient.builder().requestFactory(conexao).build();
    }

    /** So roda depois que o alerta foi mesmo gravado no banco. */
    @TransactionalEventListener
    public void aoCriarAlerta(AlertaCriado alerta) {
        if (!endereco.isEmpty()) {
            fila.execute(() -> enviar(alerta));
        }
    }

    private void enviar(AlertaCriado alerta) {
        try {
            discord.post().uri(URI.create(endereco))
                    .contentType(MediaType.APPLICATION_JSON)
                    // Sem mencoes: o nome de uma biblioteca nao pode chamar @everyone
                    .body(Map.of("content", montarTexto(alerta), "allowed_mentions", Map.of("parse", List.of())))
                    .retrieve().toBodilessEntity();
        } catch (RestClientResponseException e) {
            LOG.warn("O Discord recusou o aviso com o codigo {}", e.getStatusCode().value());
        } catch (RuntimeException e) {
            // A mensagem do erro traria o endereco, que e secreto
            LOG.warn("Nao foi possivel avisar no Discord: {}", e.getClass().getSimpleName());
        }
    }

    static String montarTexto(AlertaCriado alerta) {
        String texto = "Comportamento novo em " + codigo(alerta.projeto()) + ": " + codigo(alerta.biblioteca())
                + " " + alerta.acao() + " " + codigo(alerta.destino());
        if (alerta.chamadoPor() != null && !alerta.chamadoPor().isBlank()) {
            texto += "\nChamado por: " + codigo(alerta.chamadoPor());
        }
        if (alerta.codigo() != null && !alerta.codigo().isBlank()) {
            texto += "\nFeito em: " + codigo(alerta.codigo());
        }
        return texto;
    }

    private static String codigo(String texto) {
        String limpo = texto.replace('`', '\'');
        return "`" + (limpo.length() > LIMITE_POR_CAMPO ? limpo.substring(0, LIMITE_POR_CAMPO) : limpo) + "`";
    }

    @PreDestroy
    void encerrar() {
        fila.shutdownNow();
    }
}
