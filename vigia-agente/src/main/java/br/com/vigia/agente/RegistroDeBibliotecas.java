package br.com.vigia.agente;

import java.net.URL;
import java.util.Set;
import java.util.TreeSet;
import java.util.concurrent.ConcurrentHashMap;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class RegistroDeBibliotecas {

    // No JAR do Spring Boot, o codigo do proprio sistema fica em BOOT-INF/classes
    private static final Pattern CODIGO_DO_SISTEMA =
            Pattern.compile("([^/]+\\.[jw]ar)[!/]+(?:BOOT|WEB)-INF/classes$");

    private final Set<String> bibliotecas = ConcurrentHashMap.newKeySet();

    public void registrar(URL origem) {
        bibliotecas.add(extrairNome(origem.toString()));
    }

    public void imprimir() {
        System.out.println("[VIGIA] Bibliotecas usadas: " + bibliotecas.size());
        for (String nome : new TreeSet<>(bibliotecas)) {
            System.out.println("[VIGIA]  - " + nome);
        }
    }

    static String extrairNome(String caminho) {
        while (caminho.endsWith("/") || caminho.endsWith("!")) {
            caminho = caminho.substring(0, caminho.length() - 1);
        }
        Matcher sistema = CODIGO_DO_SISTEMA.matcher(caminho);
        if (sistema.find()) {
            return sistema.group(1);
        }
        return caminho.substring(caminho.lastIndexOf('/') + 1);
    }
}
