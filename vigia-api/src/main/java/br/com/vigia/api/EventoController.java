package br.com.vigia.api;

import java.util.List;

import jakarta.validation.Valid;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/eventos")
public class EventoController {

    private final EventoRepository repositorio;
    private final AnalisadorDeComportamento analisador;

    public EventoController(EventoRepository repositorio, AnalisadorDeComportamento analisador) {
        this.repositorio = repositorio;
        this.analisador = analisador;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public EventoSalvo registrar(@Valid @RequestBody Evento evento) {
        analisador.analisar(evento);
        return repositorio.save(new EventoSalvo(evento));
    }

    @GetMapping
    public List<EventoSalvo> listar() {
        return repositorio.findAllByOrderByIdDesc();
    }
}
