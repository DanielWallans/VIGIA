package br.com.vigia.api;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public record Evento(
        @NotBlank @Size(max = 255) @Pattern(regexp = SEM_CONTROLE) String biblioteca,
        @NotBlank @Size(max = 255) @Pattern(regexp = SEM_CONTROLE) String acao,
        @NotBlank @Size(max = 255) @Pattern(regexp = SEM_CONTROLE) String destino,
        @Size(max = 1000) @Pattern(regexp = SEM_CONTROLE) String chamadoPor) {

    // Quebras de linha permitiriam forjar linhas no log
    private static final String SEM_CONTROLE = "\\P{Cntrl}*";
}
