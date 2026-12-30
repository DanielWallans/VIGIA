package br.com.vigia.agente;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.io.File;
import java.net.URI;
import java.util.List;

import br.com.vigia.agente.RegistroDeAcoes.Passo;

import org.junit.jupiter.api.Test;

class RegistroDeAcoesTests {

    private static final Passo BIBLIOTECA = new Passo(new Origem("mysql-8.3.0.jar", false), "com.mysql.Io.ligar, linha 8");
    private static final Passo SISTEMA = new Passo(new Origem("Código do projeto", true), "loja.Banco.abrir, linha 97");

    @Test
    void guardaSoOSiteDoLink() {
        assertEquals("wa.me", RegistroDeAcoes.descreverLink(URI.create("https://WA.me/5511999998888?text=segredo")));
        assertEquals("link mailto", RegistroDeAcoes.descreverLink(URI.create("mailto:alguem@exemplo.test")));
    }

    @Test
    void guardaSoOTipoDoArquivo() {
        assertEquals("arquivo .pdf", RegistroDeAcoes.descreverArquivo(new File("Orcamento de Fulano.PDF")));
        assertEquals("arquivo sem extensão", RegistroDeAcoes.descreverArquivo(new File("leiame")));
    }

    @Test
    void prefereALinhaDoProprioSistema() {
        assertEquals("loja.Banco.abrir, linha 97", RegistroDeAcoes.escolherCodigo(List.of(BIBLIOTECA, SISTEMA)));
        assertEquals("com.mysql.Io.ligar, linha 8", RegistroDeAcoes.escolherCodigo(List.of(BIBLIOTECA)));
        assertEquals("", RegistroDeAcoes.escolherCodigo(List.of()));
    }

    @Test
    void mostraOMetodoEmQueALambdaFoiEscrita() {
        assertEquals("loja.Tela.salvar, linha 5", RegistroDeAcoes.descreverCodigo("loja.Tela", "lambda$salvar$3", 5));
        assertEquals("loja.Tela.salvar", RegistroDeAcoes.descreverCodigo("loja.Tela", "salvar", -1));
    }
}
