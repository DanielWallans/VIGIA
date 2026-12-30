package br.com.vigia.agente;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.Test;

class OrigemTests {

    @Test
    void pegaONomeDoJar() {
        assertEquals(new Origem("lib-pdf-2.1.jar", false), identificar("file:/C:/libs/lib-pdf-2.1.jar"));
    }

    @Test
    void pegaABibliotecaDeDentroDoJarDoSpringBoot() {
        assertEquals(new Origem("spring-web-7.1.1.jar", false),
                identificar("jar:nested:/C:/app/loja-1.0.jar/!BOOT-INF/lib/spring-web-7.1.1.jar!/"));
    }

    @Test
    void reconheceOCodigoDoSistema() {
        assertEquals(new Origem("loja-1.0.jar", true),
                identificar("jar:nested:/C:/app/loja-1.0.jar/!BOOT-INF/classes/!/"));
        assertEquals(new Origem("loja-1.0.jar", true), identificar("file:/C:/app/loja-1.0.jar"));
    }

    @Test
    void pastaDeClassesEOCodigoDoProjeto() {
        assertEquals(new Origem("Código do projeto", true), identificar("file:/C:/loja/target/classes/"));
        assertEquals(new Origem("Código do projeto", true), identificar("file:/C:/loja/build/classes/java/main/"));
    }

    private static Origem identificar(String endereco) {
        return Origem.identificar(endereco, "loja-1.0.jar");
    }
}
