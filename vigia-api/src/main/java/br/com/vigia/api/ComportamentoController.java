package br.com.vigia.api;

import java.util.List;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class ComportamentoController {

    private final ComportamentoRepository repositorio;

    public ComportamentoController(ComportamentoRepository repositorio) {
        this.repositorio = repositorio;
    }

    @GetMapping("/comportamentos")
    public List<Comportamento> listar() {
        return repositorio.findAllByOrderByProjetoAscBibliotecaAscIdAsc();
    }

    @GetMapping("/alertas")
    public List<Comportamento> alertas() {
        return repositorio.findBySituacaoOrderByIdDesc(Situacao.ALERTA);
    }
}
