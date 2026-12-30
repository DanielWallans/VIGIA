package br.com.vigia.agente;

import java.util.regex.Matcher;
import java.util.regex.Pattern;

/** De onde veio uma classe: o nome do JAR, ou o codigo do proprio sistema observado. */
public record Origem(String nome, boolean doProjeto) {

    static final String CODIGO_DO_PROJETO = "Código do projeto";

    // No JAR do Spring Boot, o codigo do proprio sistema fica em BOOT-INF/classes
    private static final Pattern DENTRO_DO_JAR =
            Pattern.compile("([^/]+\\.[jw]ar)[!/]+(?:BOOT|WEB)-INF/classes$");

    static Origem identificar(String endereco, String jarExecutado) {
        String caminho = endereco.replaceFirst("[/!]+$", "");
        Matcher sistema = DENTRO_DO_JAR.matcher(caminho);
        if (sistema.find()) {
            return new Origem(sistema.group(1), true);
        }
        // Classes soltas em uma pasta: o sistema esta rodando pela IDE
        if (endereco.startsWith("file:") && endereco.endsWith("/")) {
            return new Origem(CODIGO_DO_PROJETO, true);
        }
        String nome = caminho.substring(caminho.lastIndexOf('/') + 1);
        return new Origem(nome, nome.equals(jarExecutado));
    }
}
