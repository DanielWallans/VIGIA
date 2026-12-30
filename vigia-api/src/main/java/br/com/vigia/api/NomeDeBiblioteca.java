package br.com.vigia.api;

import java.util.regex.Matcher;
import java.util.regex.Pattern;

/** Separa "spring-web-7.1.1.jar" em nome (spring-web) e versao (7.1.1). */
public record NomeDeBiblioteca(String nome, String versao) {

    static final String SEM_VERSAO = "desconhecida";

    private static final Pattern FORMATO = Pattern.compile("^(.+?)-(\\d.*)\\.jar$");

    public static NomeDeBiblioteca separar(String arquivo) {
        Matcher partes = FORMATO.matcher(arquivo);
        if (partes.matches()) {
            return new NomeDeBiblioteca(partes.group(1), partes.group(2));
        }
        return new NomeDeBiblioteca(arquivo.replaceFirst("\\.jar$", ""), SEM_VERSAO);
    }
}
