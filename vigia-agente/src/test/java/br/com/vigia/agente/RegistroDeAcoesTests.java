package br.com.vigia.agente;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.File;
import java.lang.StackWalker.StackFrame;
import java.net.URI;
import java.util.List;
import java.util.stream.Stream;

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

    @Test
    void oNavegadorAbertoPorUmLinkNaoContaComoComando() {
        StackFrame java = quadro(ProcessBuilder.class, "start");
        StackFrame link = quadro(java.awt.Desktop.class, "browse");
        StackFrame sistema = quadro(RegistroDeAcoesTests.class, "enviar");

        assertTrue(RegistroDeAcoes.abreONavegador(Stream.of(java, link, sistema)));
        assertFalse(RegistroDeAcoes.abreONavegador(Stream.of(java, sistema)));
        assertFalse(RegistroDeAcoes.abreONavegador(Stream.of(java, sistema, link, sistema)));
        assertFalse(RegistroDeAcoes.abreONavegador(Stream.of(java, quadro(java.awt.Desktop.class, "open"), sistema)));
    }

    private static StackFrame quadro(Class<?> classe, String metodo) {
        return new StackFrame() {
            @Override
            public String getClassName() {
                return classe.getName();
            }

            @Override
            public String getMethodName() {
                return metodo;
            }

            @Override
            public Class<?> getDeclaringClass() {
                return classe;
            }

            @Override
            public int getByteCodeIndex() {
                return 0;
            }

            @Override
            public String getFileName() {
                return null;
            }

            @Override
            public int getLineNumber() {
                return 1;
            }

            @Override
            public boolean isNativeMethod() {
                return false;
            }

            @Override
            public StackTraceElement toStackTraceElement() {
                throw new UnsupportedOperationException();
            }
        };
    }
}
