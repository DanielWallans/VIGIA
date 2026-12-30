package br.com.vigia.api;

import java.time.Instant;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;

/** Um comportamento pronto para aparecer na tela, com a data ja formatada. */
public record ItemDoPainel(Long id, String biblioteca, String versao, String acao, String destino,
                           boolean alerta, long vezes, String primeiraVez, String ultimaVez) {

    private static final DateTimeFormatter FORMATO =
            DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm").withZone(ZoneId.systemDefault());

    public static ItemDoPainel de(Comportamento comportamento) {
        return new ItemDoPainel(
                comportamento.getId(),
                comportamento.getBiblioteca(),
                comportamento.getVersao(),
                descrever(comportamento.getAcao()),
                comportamento.getDestino(),
                comportamento.getSituacao() == Situacao.ALERTA,
                comportamento.getVezes(),
                formatar(comportamento.getPrimeiraVez()),
                formatar(comportamento.getUltimaVez()));
    }

    private static String descrever(String acao) {
        return acao.equals("CONEXAO") ? "conectou em" : acao;
    }

    private static String formatar(Instant momento) {
        return FORMATO.format(momento);
    }
}
