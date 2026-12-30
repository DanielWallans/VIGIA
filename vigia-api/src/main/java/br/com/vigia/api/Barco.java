package br.com.vigia.api;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/** Uma biblioteca no painel, com tudo o que ela ja fez. */
public record Barco(int numero, String nome, List<ItemDoPainel> itens) {

    public static List<Barco> agrupar(List<ItemDoPainel> itens) {
        Map<String, List<ItemDoPainel>> porNome = new LinkedHashMap<>();
        for (ItemDoPainel item : itens) {
            porNome.computeIfAbsent(item.biblioteca(), nome -> new ArrayList<>()).add(item);
        }
        List<Barco> barcos = new ArrayList<>();
        porNome.forEach((nome, doBarco) -> barcos.add(new Barco(barcos.size() + 1, nome, doBarco)));
        return barcos;
    }

    public List<Bandeira> bandeiras() {
        return Bandeira.de(nome);
    }

    /** Fica no porto quem tem pelo menos um comportamento considerado normal. */
    public boolean noPorto() {
        return itens.stream().anyMatch(item -> !item.alerta());
    }
}
