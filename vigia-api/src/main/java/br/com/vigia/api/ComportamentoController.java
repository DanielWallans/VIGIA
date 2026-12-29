package br.com.vigia.api;

import java.util.List;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class ComportamentoController {

    private final ComportamentoRepository repositorio;
    private final AnalisadorDeComportamento analisador;

    public ComportamentoController(ComportamentoRepository repositorio,
                                   AnalisadorDeComportamento analisador) {
        this.repositorio = repositorio;
        this.analisador = analisador;
    }

    @GetMapping("/comportamentos")
    public List<Comportamento> listar() {
        return repositorio.findAllByOrderByBibliotecaAscIdAsc();
    }

    @GetMapping("/alertas")
    public List<Comportamento> alertas() {
        return repositorio.findBySituacaoOrderByIdDesc(Situacao.ALERTA);
    }

    @PostMapping("/alertas/{id}/aprovar")
    public ResponseEntity<Comportamento> aprovar(@PathVariable("id") Long id) {
        return ResponseEntity.of(analisador.aprovar(id));
    }
}
