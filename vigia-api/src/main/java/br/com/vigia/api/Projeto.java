package br.com.vigia.api;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

/** O modo escolhido no painel para um projeto. Sem escolha, nao ha registro e vale o modo inicial. */
@Entity
@Table(name = "projetos")
public class Projeto {

    public static final String SEM_NOME = "sem-nome";
    public static final String CODIGO_DO_PROJETO = "Código do projeto";
    public static final int TAMANHO_DO_NOME = 100;

    @Id
    @Column(length = TAMANHO_DO_NOME)
    private String nome;

    @Column(nullable = false)
    private boolean aprendendo;

    protected Projeto() {
    }

    public Projeto(String nome, boolean aprendendo) {
        this.nome = nome;
        this.aprendendo = aprendendo;
    }

    public String getNome() {
        return nome;
    }

    public boolean isAprendendo() {
        return aprendendo;
    }
}
