package br.com.vigia.api;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.Optional;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.transaction.annotation.Transactional;

@SpringBootTest
@Transactional
class CadastroDeProjetosTests {

    @Autowired
    private CadastroDeProjetos cadastro;
    @Autowired
    private EventoController agente;
    @Autowired
    private ComportamentoRepository comportamentos;
    @Autowired
    private ModoDoProjeto modo;

    @BeforeEach
    void preparar() {
        enviar("teste-a", "normal.test:443");
        modo.mudar("teste-a", false);
    }

    @Test
    void renomearLevaOHistoricoEOModo() {
        assertEquals(Optional.empty(), cadastro.renomear("teste-a", " teste-b "));

        assertFalse(comportamentos.existsByProjeto("teste-a"));
        assertTrue(comportamentos.existsByProjeto("teste-b"));
        assertFalse(modo.estaAprendendo("teste-b"));
    }

    @Test
    void oAgenteComONomeAntigoContinuaVigiado() {
        cadastro.renomear("teste-a", "teste-b");
        cadastro.renomear("teste-b", "teste-c");

        enviar("teste-a", "estranho.test:443");

        assertFalse(comportamentos.existsByProjeto("teste-a"));
        assertEquals(1, comportamentos.findByProjetoAndSituacaoOrderByIdDesc("teste-c", Situacao.ALERTA).size());
    }

    @Test
    void podeVoltarAoNomeAntigo() {
        cadastro.renomear("teste-a", "teste-b");
        assertEquals(Optional.empty(), cadastro.renomear("teste-b", "teste-a"));

        enviar("teste-b", "normal.test:443");
        enviar("teste-a", "normal.test:443");
        assertEquals(3, comportamentos.findByProjetoOrderByBibliotecaAscIdAsc("teste-a").get(0).getVezes());
    }

    @Test
    void naoMisturaDoisProjetos() {
        enviar("teste-outro", "normal.test:443");
        cadastro.renomear("teste-outro", "teste-novo");

        assertTrue(cadastro.renomear("teste-a", "teste-novo").isPresent());
        assertTrue(cadastro.renomear("teste-a", "teste-outro").isPresent());
        assertTrue(cadastro.renomear("teste-a", "  ").isPresent());
        assertTrue(cadastro.renomear("teste-nenhum", "teste-x").isPresent());
        assertTrue(comportamentos.existsByProjeto("teste-a"));
    }

    @Test
    void apagarSoTiraAqueleProjeto() {
        enviar("teste-outro", "normal.test:443");

        assertTrue(cadastro.apagar("teste-a"));

        assertFalse(comportamentos.existsByProjeto("teste-a"));
        assertTrue(comportamentos.existsByProjeto("teste-outro"));
        assertFalse(cadastro.apagar("teste-a"));
    }

    private void enviar(String projeto, String destino) {
        agente.registrar(new Evento(projeto, "teste-lib-1.0.jar", "CONEXAO", destino, "", ""));
    }
}
