package br.com.vigia.api;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.sql.Connection;
import java.sql.SQLException;
import java.sql.Statement;

import javax.sql.DataSource;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.core.io.ClassPathResource;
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
                sql.execute("CREATE TEMP TABLE comportamentos (biblioteca text, versao text, acao text, destino text, "
                        + "CONSTRAINT uk1i8uprc76xcovk8jqtwdu6ta6 UNIQUE (biblioteca, versao, acao, destino))");
                sql.execute("INSERT INTO comportamentos VALUES ('lib', '1.0', 'CONEXAO', 'a:1')");

                ClassPathResource script = new ClassPathResource("atualizar-tabelas.sql");
                ScriptUtils.executeSqlScript(conexao, script);
                ScriptUtils.executeSqlScript(conexao, script);

                sql.execute("INSERT INTO comportamentos VALUES ('lib', '1.0', 'CONEXAO', 'a:1', 'loja')");
                try (var linhas = sql.executeQuery(
                        "SELECT string_agg(projeto, ',' ORDER BY projeto) FROM comportamentos")) {
                    linhas.next();
                    assertEquals("loja,sem-nome", linhas.getString(1));
                }
            } finally {
                conexao.rollback();
                conexao.setAutoCommit(true);
            }
        }
    }
}
