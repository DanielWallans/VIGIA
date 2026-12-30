package br.com.vigia.agente;

import java.net.URL;
import java.util.Set;
import java.util.TreeSet;
import java.util.concurrent.ConcurrentHashMap;

public class RegistroDeBibliotecas {

    private final Set<String> bibliotecas = ConcurrentHashMap.newKeySet();

    public void registrar(URL origem) {
        bibliotecas.add(Origem.identificar(origem.toString(), "").nome());
    }

    public void imprimir() {
        System.out.println("[VIGIA] Bibliotecas usadas: " + bibliotecas.size());
        for (String nome : new TreeSet<>(bibliotecas)) {
            System.out.println("[VIGIA]  - " + nome);
        }
    }
}
