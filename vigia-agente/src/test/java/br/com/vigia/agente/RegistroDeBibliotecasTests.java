package br.com.vigia.agente;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.Test;

class RegistroDeBibliotecasTests {

    @Test
    void pegaONomeDoJar() {
        assertEquals("lib-pdf-2.1.jar",
                RegistroDeBibliotecas.extrairNome("file:/C:/libs/lib-pdf-2.1.jar"));
    }

    @Test
    void pegaABibliotecaDeDentroDoJarDoSpringBoot() {
        assertEquals("spring-web-7.1.1.jar", RegistroDeBibliotecas.extrairNome(
                "jar:nested:/C:/app/loja-1.0.jar/!BOOT-INF/lib/spring-web-7.1.1.jar!/"));
    }

    @Test
    void codigoDoSistemaRecebeONomeDoSistema() {
        assertEquals("loja-1.0.jar", RegistroDeBibliotecas.extrairNome(
                "jar:nested:/C:/app/loja-1.0.jar/!BOOT-INF/classes/!/"));
    }

    @Test
    void pastaDeClassesUsaONomeDaPasta() {
        assertEquals("classes", RegistroDeBibliotecas.extrairNome("file:/C:/loja/target/classes/"));
    }
}
