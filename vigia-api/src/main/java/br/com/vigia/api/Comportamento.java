package br.com.vigia.api;

import java.time.Instant;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;

@Entity
@Table(name = "comportamentos", uniqueConstraints = @UniqueConstraint(
        name = "comportamentos_unicos",
        columnNames = {"projeto", "biblioteca", "versao", "acao", "destino"}))
public class Comportamento {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = Projeto.TAMANHO_DO_NOME)
    private String projeto;

    @Column(nullable = false)
    private String biblioteca;

    @Column(nullable = false)
    private String versao;

    @Column(nullable = false)
    private String acao;

    @Column(nullable = false)
    private String destino;

    @Column(length = 1000)
    private String chamadoPor;

    @Column(length = Evento.TAMANHO_DO_CODIGO)
    private String codigo;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private Situacao situacao;

    @Column(nullable = false)
    private long vezes;

    @Column(nullable = false)
    private Instant primeiraVez;

    @Column(nullable = false)
    private Instant ultimaVez;

    protected Comportamento() {
    }

    public Comportamento(NomeDeBiblioteca biblioteca, Evento evento, Situacao situacao) {
        this.projeto = evento.projeto();
        this.biblioteca = biblioteca.nome();
        this.versao = biblioteca.versao();
        this.acao = evento.acao();
        this.destino = evento.destino();
        this.chamadoPor = evento.chamadoPor();
        this.codigo = evento.codigo();
        this.situacao = situacao;
        this.vezes = 1;
        this.primeiraVez = Instant.now();
        this.ultimaVez = primeiraVez;
    }

    public String descreverBiblioteca() {
        return temVersao() ? biblioteca + " " + versao : biblioteca;
    }

    public boolean temVersao() {
        return !versao.equals(NomeDeBiblioteca.SEM_VERSAO);
    }

    public String descreverAcao() {
        return switch (acao) {
            case "CONEXAO" -> "conectou em";
            case "COMANDO" -> "executou";
            case "LINK" -> "abriu no navegador";
            case "ARQUIVO" -> "abriu";
            default -> acao;
        };
    }

    /** O agente avisa uma vez por execucao do sistema, entao "vezes" conta execucoes. */
    public void repetir(Evento evento) {
        vezes++;
        // A linha muda quando o codigo muda: vale a mais recente
        if (!evento.codigo().isEmpty()) {
            codigo = evento.codigo();
        }
        ultimaVez = Instant.now();
    }

    public void aprovar() {
        situacao = Situacao.NORMAL;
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

    public String getVersao() {
        return versao;
    }

    public String getAcao() {
        return acao;
    }

    public String getDestino() {
        return destino;
    }

    public String getChamadoPor() {
        return chamadoPor;
    }

    public String getCodigo() {
        return codigo;
    }

    public Situacao getSituacao() {
        return situacao;
    }

    public long getVezes() {
        return vezes;
    }

    public Instant getPrimeiraVez() {
        return primeiraVez;
    }

    public Instant getUltimaVez() {
        return ultimaVez;
    }
}
