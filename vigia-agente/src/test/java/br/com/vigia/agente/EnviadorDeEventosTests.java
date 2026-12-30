package br.com.vigia.agente;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.Test;

class EnviadorDeEventosTests {

    @Test
    void escapaBarrasAspasEQuebrasDeLinha() {
        String json = EnviadorDeEventos.montarJson("loja", "lib.jar", "COMANDO", "C:\\a \"b\"\nc", "", "loja.App.main, linha 3");

        assertEquals("{\"projeto\":\"loja\",\"biblioteca\":\"lib.jar\",\"acao\":\"COMANDO\","
                + "\"destino\":\"C:\\\\a \\\"b\\\" c\",\"chamadoPor\":\"\",\"codigo\":\"loja.App.main, linha 3\"}", json);
    }
}
