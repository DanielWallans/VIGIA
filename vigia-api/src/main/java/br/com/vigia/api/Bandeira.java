package br.com.vigia.api;

import java.util.List;
import java.util.Random;

/**
 * Bandeira de sinalizacao, como as dos navios. Cada biblioteca iça sempre as mesmas duas,
 * sorteadas a partir do nome, para ser reconhecida de longe em qualquer versao.
 */
public record Bandeira(String desenho, String cores) {

    private static final String[] DESENHOS = {
            "metades", "faixas", "cruz", "diagonal", "moldura", "quadrantes", "disco", "losango", "listras", "canto"};

    private static final String[] CORES = {
            "azul-branco", "vermelho-branco", "amarelo-azul", "amarelo-vermelho", "preto-amarelo", "preto-branco"};

    public static List<Bandeira> de(String biblioteca) {
        Random sorteio = new Random(biblioteca.hashCode());
        return List.of(sortear(sorteio), sortear(sorteio));
    }

    private static Bandeira sortear(Random sorteio) {
        return new Bandeira(
                DESENHOS[sorteio.nextInt(DESENHOS.length)], CORES[sorteio.nextInt(CORES.length)]);
    }
}
