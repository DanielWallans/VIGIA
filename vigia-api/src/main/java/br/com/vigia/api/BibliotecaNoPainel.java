package br.com.vigia.api;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/** Uma biblioteca no painel, com tudo o que ela ja fez. */
public record BibliotecaNoPainel(String nome, List<ItemDoPainel> itens) {

    public static List<BibliotecaNoPainel> agrupar(List<ItemDoPainel> itens) {
        Map<String, List<ItemDoPainel>> porNome = new LinkedHashMap<>();
        for (ItemDoPainel item : itens) {
            porNome.computeIfAbsent(item.biblioteca(), nome -> new ArrayList<>()).add(item);
        }
        return porNome.entrySet().stream()
                .map(grupo -> new BibliotecaNoPainel(grupo.getKey(), grupo.getValue()))
                .toList();
    }

    public boolean alerta() {
        return itens.stream().anyMatch(ItemDoPainel::alerta);
    }
}
