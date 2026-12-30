package br.com.vigia.api;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

/** Um nome antigo de um projeto. O agente continua mandando esse nome ate alguem trocar a configuracao. */
@Entity
@Table(name = "apelidos")
public class Apelido {

    @Id
    @Column(length = Projeto.TAMANHO_DO_NOME)
    private String nome;

    @Column(nullable = false, length = Projeto.TAMANHO_DO_NOME)
    private String projeto;

    protected Apelido() {
    }

    public Apelido(String nome, String projeto) {
        this.nome = nome;
        this.projeto = projeto;
    }

    public String getNome() {
        return nome;
    }

    public String getProjeto() {
        return projeto;
    }
}
