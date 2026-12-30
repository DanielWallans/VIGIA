package br.com.vigia.agente;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.util.Properties;

import org.junit.jupiter.api.Test;

class NomeDoProjetoTests {

    @Test
    void usaONomeEscolhido() {
        assertEquals("minha loja", descobrir(" minha loja ", "C:\\app\\loja-1.0.jar", "C:\\app\\loja-1.0.jar"));
    }

    @Test
    void usaONomeDoJarSemAVersao() {
        assertEquals("loja", descobrir("", "C:\\app\\loja-1.0.jar", "C:\\app\\loja-1.0.jar --server.port=9000"));
        assertEquals("loja-api", descobrir("", "loja-api.jar", "loja-api.jar"));
    }

    @Test
    void naIdeUsaAPastaDoProjeto() {
        assertEquals("estoque", descobrir("", "C:\\estoque\\target\\classes;C:\\libs\\a.jar", "br.com.App"));
        assertEquals("estoque", descobrir("", "C:\\Temp\\classpath123.jar", "br.com.App"));
    }

    private static String descobrir(String escolhido, String classpath, String comando) {
        Properties sistema = new Properties();
        sistema.setProperty("vigia.projeto", escolhido);
        sistema.setProperty("java.class.path", classpath);
        sistema.setProperty("sun.java.command", comando);
        sistema.setProperty("user.dir", "C:\\estoque\\");
        return NomeDoProjeto.descobrir(sistema);
    }
}
