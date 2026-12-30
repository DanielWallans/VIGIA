package br.com.vigia.api;

import java.time.Instant;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

@Entity
@Table(name = "eventos")
public class EventoSalvo {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = Projeto.TAMANHO_DO_NOME)
    private String projeto;

    @Column(nullable = false)
    private String biblioteca;

    @Column(nullable = false)
    private String acao;

    @Column(nullable = false)
    private String destino;

    @Column(nullable = false)
    private Instant registradoEm;

    protected EventoSalvo() {
    }

    public EventoSalvo(Evento evento) {
        this.projeto = evento.projeto();
        this.biblioteca = evento.biblioteca();
        this.acao = evento.acao();
        this.destino = evento.destino();
        this.registradoEm = Instant.now();
    }

    public Long getId() {
        return id;
    }

    public String getProjeto() {
        return projeto;
    }

    public String getBiblioteca() {
        return biblioteca;
    }

    public String getAcao() {
        return acao;
    }

    public String getDestino() {
        return destino;
    }

    public Instant getRegistradoEm() {
        return registradoEm;
    }
}
