package br.com.vigia.api;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.Test;

class EventoTests {

    @Test
    void oNomeAntigoDoCodigoDoProjetoEReconhecido() {
        Evento evento = new Evento("loja", "classes", "CONEXAO", "a:1", "x.jar, classes, classes-extras.jar", null);

        assertEquals("Código do projeto", evento.biblioteca());
        assertEquals("x.jar, Código do projeto, classes-extras.jar", evento.chamadoPor());
        assertEquals("", evento.codigo());
    }

    @Test
    void codigoEstranhoNaoDerrubaOEvento() {
        Evento evento = new Evento("loja", "a.jar", "CONEXAO", "a:1", "", "x\ny" + "z".repeat(900));

        assertEquals(500, evento.codigo().length());
        assertEquals("x yz", evento.codigo().substring(0, 4));
    }
}
