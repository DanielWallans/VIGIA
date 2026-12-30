package br.com.vigia.api;

import java.text.Normalizer;
import java.util.Locale;
import java.util.regex.Pattern;

/** Monta as linhas que ligam o agente em um projeto. */
public record LigacaoDeProjeto(String projeto, String arquivo, String endereco) {

    static final String AGENTE = "C:\\vigia\\vigia-agente.jar";

    // O nome vai para dentro de um .bat: nada que o Windows possa entender como comando
    private static final Pattern ARQUIVO_ACEITO = Pattern.compile("[\\w][\\w .-]{0,99}\\.(bat|cmd|jar)");

    /** Um nome sem espacos nem acentos funciona igual no IntelliJ, no terminal e no .bat. */
    static String simplificar(String nome) {
        String simples = Normalizer.normalize(nome, Normalizer.Form.NFD)
                .replaceAll("\\p{M}", "").toLowerCase(Locale.ROOT)
                .replaceAll("[^a-z0-9._]+", "-").replaceAll("^[-.]+|[-.]+$", "");
        return simples.length() > Projeto.TAMANHO_DO_NOME ? simples.substring(0, Projeto.TAMANHO_DO_NOME) : simples;
    }

    static boolean aceita(String arquivo) {
        return ARQUIVO_ACEITO.matcher(arquivo).matches();
    }

    public String opcoes() {
        return "-javaagent:" + AGENTE + "=" + endereco + "/eventos -Dvigia.projeto=" + projeto;
    }

    public String iniciador() {
        String abrir = arquivo.endsWith(".jar") ? "java -jar \"%~dp0" + arquivo + "\"" : "call \"%~dp0" + arquivo + "\"";
        return """
                @echo off
                :: Abre o projeto %1$s com o Vigia observando as bibliotecas.
                :: Coloque este arquivo na mesma pasta de "%2$s".
                setlocal
                cd /d "%%~dp0"

                if not exist "%3$s" (
                    echo [ERRO] Nao encontrei o agente em %3$s
                    pause
                    exit /b 1
                )

                :: So o comando "java" le esta variavel: a compilacao nao e afetada
                set "JDK_JAVA_OPTIONS=%4$s"
                %5$s
                """.formatted(projeto, arquivo, AGENTE, opcoes(), abrir).replace("\n", "\r\n");
    }
}
