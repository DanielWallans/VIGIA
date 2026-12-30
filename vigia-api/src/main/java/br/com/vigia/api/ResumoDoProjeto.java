package br.com.vigia.api;

import java.time.Instant;
import java.util.Comparator;
import java.util.List;
import java.util.Optional;

/** Um projeto na lista do painel. */
public record ResumoDoProjeto(String nome, long alertas, Instant ultimaVez) {

    /** O projeto pedido; sem pedido, um que tenha alerta ou, se nao houver, o mais recente. */
    public static Optional<ResumoDoProjeto> escolher(List<ResumoDoProjeto> projetos, String pedido) {
        return projetos.stream().filter(projeto -> projeto.nome().equals(pedido)).findFirst()
                .or(() -> projetos.stream().max(
                        Comparator.comparing((ResumoDoProjeto projeto) -> projeto.alertas() > 0)
                                .thenComparing(ResumoDoProjeto::ultimaVez)));
    }
}
