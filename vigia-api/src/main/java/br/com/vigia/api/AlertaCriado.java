package br.com.vigia.api;

public record AlertaCriado(String projeto, String biblioteca, String versao, String acao, String destino,
                           String chamadoPor) {

    public static AlertaCriado de(Comportamento comportamento) {
        return new AlertaCriado(comportamento.getProjeto(), comportamento.getBiblioteca(), comportamento.getVersao(),
                comportamento.descreverAcao(), comportamento.getDestino(), comportamento.getChamadoPor());
    }
}
