package br.com.vigia.agente;

import java.util.HashSet;
import java.util.Set;
import java.net.URL;
import java.util.TreeSet;
import java.util.concurrent.ConcurrentHashMap;

public class RegistroDeBibliotecas {
    private final Set<String> bibliotecas = ConcurrentHashMap.newKeySet();

public void registrar (URL origem) {
    bibliotecas.add(extrairNome( origem.toString()));
}
public void imprimir () {
    System.out.println("[VIGIA] Bibliotecas usadas " + bibliotecas.size());
    for (String nome : new TreeSet<>(bibliotecas)) {
        System.out.println("[VIGIA] - " + nome);
    }
}

static String extrairNome(String caminho) {
    while (caminho.endsWith("/") || caminho.endsWith("!")) {
        caminho = caminho.substring(0, caminho.length() - 1);
    }
    return caminho.substring(caminho.lastIndexOf("/") + 1);
}
}
