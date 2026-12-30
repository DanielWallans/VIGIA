package br.com.vigia.api;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public record Evento(
        @Size(max = Projeto.TAMANHO_DO_NOME) @Pattern(regexp = SEM_CONTROLE) String projeto,
        @NotBlank @Size(max = 255) @Pattern(regexp = SEM_CONTROLE) String biblioteca,
        @NotBlank @Size(max = 255) @Pattern(regexp = SEM_CONTROLE) String acao,
        @NotBlank @Size(max = 255) @Pattern(regexp = SEM_CONTROLE) String destino,
        @Size(max = 1000) @Pattern(regexp = SEM_CONTROLE) String chamadoPor,
        String codigo) {

    // Quebras de linha permitiriam forjar linhas no log
    private static final String SEM_CONTROLE = "\\P{Cntrl}*";

    static final int TAMANHO_DO_CODIGO = 500;

    /** Agentes antigos nao mandam o projeto nem o codigo, e chamam o codigo do projeto de "classes". */
    public Evento {
        projeto = projeto == null || projeto.isBlank() ? Projeto.SEM_NOME : projeto.strip();
        biblioteca = trocarNomeAntigo(biblioteca);
        chamadoPor = trocarNomeAntigo(chamadoPor);
        codigo = limpar(codigo);
    }

    public Evento noProjeto(String outro) {
        return new Evento(outro, biblioteca, acao, destino, chamadoPor, codigo);
    }

    private static String trocarNomeAntigo(String nomes) {
        return nomes == null ? null
                : nomes.replaceAll("(^|, )classes(?=,|$)", "$1" + Projeto.CODIGO_DO_PROJETO);
    }

    /** O codigo so ajuda a entender o alerta: se vier estranho, e ajustado, e o evento nao se perde. */
    private static String limpar(String codigo) {
        if (codigo == null) {
            return "";
        }
        String limpo = codigo.replaceAll("\\p{Cntrl}", " ");
        return limpo.length() > TAMANHO_DO_CODIGO ? limpo.substring(0, TAMANHO_DO_CODIGO) : limpo;
    }
}
