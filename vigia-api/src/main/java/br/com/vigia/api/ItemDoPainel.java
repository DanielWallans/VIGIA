package br.com.vigia.api;

import java.time.Instant;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;

/** Um comportamento pronto para aparecer na tela, com a data ja formatada. */
public record ItemDoPainel(Long id, String biblioteca, String nomeCompleto, String versao, String acao,
                           String destino, String chamadoPor, String codigo, boolean alerta, long vezes, String primeiraVez, String ultimaVez) {

    private static final DateTimeFormatter FORMATO =
            DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm").withZone(ZoneId.systemDefault());

    public static ItemDoPainel de(Comportamento comportamento) {
        return new ItemDoPainel(
                comportamento.getId(),
                comportamento.getBiblioteca(),
                comportamento.descreverBiblioteca(),
                comportamento.temVersao() ? comportamento.getVersao() : null,
                comportamento.descreverAcao(),
                comportamento.getDestino(),
                comportamento.getChamadoPor(),
                comportamento.getCodigo(),
                comportamento.getSituacao() == Situacao.ALERTA,
                comportamento.getVezes(),
                formatar(comportamento.getPrimeiraVez()),
                formatar(comportamento.getUltimaVez()));
    }

    public String execucoes() {
        return vezes == 1 ? "1 execução" : vezes + " execuções";
    }

    private static String formatar(Instant momento) {
        return FORMATO.format(momento);
    }
}
