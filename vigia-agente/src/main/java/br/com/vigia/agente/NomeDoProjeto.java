package br.com.vigia.agente;

import java.util.Properties;

/** Descobre como chamar o sistema observado, para a API nao misturar um projeto com outro. */
public class NomeDoProjeto {

    private static final int TAMANHO_MAXIMO = 100;

    /** Vale o -Dvigia.projeto; sem ele, o nome do JAR executado; sem JAR (na IDE), a pasta do projeto. */
    static String descobrir(Properties sistema) {
        String nome = sistema.getProperty("vigia.projeto", "").trim();
        if (nome.isEmpty()) {
            nome = jarExecutado(sistema).replaceFirst("(-\\d.*)?\\.jar$", "");
        }
        if (nome.isEmpty()) {
            nome = ultimaParte(sistema.getProperty("user.dir", ""));
        }
        return nome.length() > TAMANHO_MAXIMO ? nome.substring(0, TAMANHO_MAXIMO) : nome;
    }

    /** O arquivo usado no "java -jar", ou vazio se o sistema foi iniciado de outro jeito. */
    static String jarExecutado(Properties sistema) {
        String classpath = sistema.getProperty("java.class.path", "");
        // Com "java -jar", o comando comeca com o mesmo arquivo do classpath
        boolean rodandoUmJar = classpath.endsWith(".jar")
                && sistema.getProperty("sun.java.command", "").startsWith(classpath);
        return rodandoUmJar ? ultimaParte(classpath) : "";
    }

    private static String ultimaParte(String caminho) {
        String limpo = caminho.replace('\\', '/').replaceFirst("/+$", "");
        return limpo.substring(limpo.lastIndexOf('/') + 1).trim();
    }
}
