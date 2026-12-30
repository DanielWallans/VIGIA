package br.com.vigia.api;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.nio.charset.StandardCharsets;
import java.sql.Connection;
import java.sql.SQLException;
import java.sql.Statement;

import javax.sql.DataSource;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.core.io.ClassPathResource;
import org.springframework.core.io.support.EncodedResource;
import org.springframework.jdbc.datasource.init.ScriptUtils;

@SpringBootTest
class AtualizacaoDoBancoTests {

    @Autowired
    private DataSource banco;

    /** Usa tabelas temporarias, que ficam na frente das verdadeiras e somem no rollback. */
    @Test
    void bancoAntigoGanhaProjetoSemPerderDados() throws SQLException {
        try (Connection conexao = banco.getConnection(); Statement sql = conexao.createStatement()) {
            conexao.setAutoCommit(false);
            try {
                sql.execute("CREATE TEMP TABLE eventos (id bigint)");
                sql.execute("CREATE TEMP TABLE comportamentos (biblioteca text, versao text, acao text, destino text, chamado_por text, situacao text, vezes bigint, "
                        + "CONSTRAINT uk1i8uprc76xcovk8jqtwdu6ta6 UNIQUE (biblioteca, versao, acao, destino))");
                sql.execute("INSERT INTO comportamentos VALUES ('lib', '1.0', 'CONEXAO', 'a:1', 'classes, x.jar, classes-extras.jar', 'NORMAL', 1)");
                sql.execute("INSERT INTO comportamentos VALUES ('classes', '1.0', 'CONEXAO', 'b:1', '', 'NORMAL', 1)");

                EncodedResource script = new EncodedResource(
                        new ClassPathResource("atualizar-tabelas.sql"), StandardCharsets.UTF_8);
                ScriptUtils.executeSqlScript(conexao, script);
                ScriptUtils.executeSqlScript(conexao, script);

                sql.execute("INSERT INTO comportamentos VALUES ('lib', '1.0', 'CONEXAO', 'a:1', '', 'NORMAL', 1, 'loja')");
                try (var linhas = sql.executeQuery(
                        "SELECT string_agg(projeto, ',' ORDER BY projeto) FROM comportamentos WHERE destino = 'a:1'")) {
                    linhas.next();
                    assertEquals("loja,sem-nome", linhas.getString(1));
                }
                try (var linhas = sql.executeQuery(
                        "SELECT string_agg(biblioteca || '|' || chamado_por, ';' ORDER BY destino) "
                                + "FROM comportamentos WHERE projeto = 'sem-nome'")) {
                    linhas.next();
                    assertEquals("lib|Código do projeto, x.jar, classes-extras.jar;Código do projeto|", linhas.getString(1));
                }
            } finally {
                conexao.rollback();
                conexao.setAutoCommit(true);
            }
        }
    }

    @Test
    void trocarOAgenteAntesDaApiNaoImpedeAAtualizacao() throws SQLException {
        try (Connection conexao = banco.getConnection(); Statement sql = conexao.createStatement()) {
            conexao.setAutoCommit(false);
            try {
                sql.execute("CREATE TEMP TABLE eventos (id bigint)");
                sql.execute("CREATE TEMP TABLE comportamentos (projeto text, biblioteca text, versao text, acao text, "
                        + "destino text, chamado_por text, situacao text, vezes bigint, "
                        + "UNIQUE (projeto, biblioteca, versao, acao, destino))");
                sql.execute("INSERT INTO comportamentos VALUES "
                        + "('loja', 'classes', 'x', 'CONEXAO', 'a:1', '', 'NORMAL', 4), "
                        + "('loja', 'Código do projeto', 'x', 'CONEXAO', 'a:1', '', 'ALERTA', 1), "
                        + "('outra', 'classes', 'x', 'CONEXAO', 'a:1', '', 'ALERTA', 2)");

                ScriptUtils.executeSqlScript(conexao, new EncodedResource(
                        new ClassPathResource("atualizar-tabelas.sql"), StandardCharsets.UTF_8));

                try (var linhas = sql.executeQuery("SELECT string_agg(concat_ws(' ', projeto, biblioteca, situacao, vezes), "
                        + "'; ' ORDER BY projeto) FROM comportamentos")) {
                    linhas.next();
                    assertEquals("loja Código do projeto NORMAL 5; outra Código do projeto ALERTA 2", linhas.getString(1));
                }
            } finally {
                conexao.rollback();
                conexao.setAutoCommit(true);
            }
        }
    }
}
