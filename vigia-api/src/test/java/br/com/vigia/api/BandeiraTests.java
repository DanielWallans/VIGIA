package br.com.vigia.api;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;

import org.junit.jupiter.api.Test;

class BandeiraTests {

    @Test
    void mesmaBibliotecaTemSempreAsMesmasBandeiras() {
        assertEquals(Bandeira.de("lib-pdf"), Bandeira.de("lib-pdf"));
        assertNotEquals(Bandeira.de("lib-pdf"), Bandeira.de("postgresql"));
    }
}
