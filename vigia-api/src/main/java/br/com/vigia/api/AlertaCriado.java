package br.com.vigia.api;

public record AlertaCriado(String projeto, String biblioteca, String acao, String destino, String chamadoPor,
                           String codigo) {

    public static AlertaCriado de(Comportamento comportamento) {
        return new AlertaCriado(comportamento.getProjeto(), comportamento.descreverBiblioteca(),
                comportamento.descreverAcao(), comportamento.getDestino(), comportamento.getChamadoPor(),
                comportamento.getCodigo());
    }
}
