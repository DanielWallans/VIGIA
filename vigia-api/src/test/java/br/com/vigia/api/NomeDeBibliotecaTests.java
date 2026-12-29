package br.com.vigia.api;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.Test;

class NomeDeBibliotecaTests {

    @Test
    void separaNomeEVersao() {
        assertEquals(new NomeDeBiblioteca("spring-web", "7.1.1"),
                NomeDeBiblioteca.separar("spring-web-7.1.1.jar"));
        assertEquals(new NomeDeBiblioteca("log4j-to-slf4j", "2.26.1"),
                NomeDeBiblioteca.separar("log4j-to-slf4j-2.26.1.jar"));
        assertEquals(new NomeDeBiblioteca("vigia-api", "0.0.1-SNAPSHOT"),
                NomeDeBiblioteca.separar("vigia-api-0.0.1-SNAPSHOT.jar"));
    }

    @Test
    void aceitaOrigemSemVersao() {
        assertEquals(new NomeDeBiblioteca("classes", "desconhecida"),
                NomeDeBiblioteca.separar("classes"));
        assertEquals(new NomeDeBiblioteca("minha-lib", "desconhecida"),
                NomeDeBiblioteca.separar("minha-lib.jar"));
    }
}
