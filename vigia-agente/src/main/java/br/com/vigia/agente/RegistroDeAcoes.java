package br.com.vigia.agente;

import java.lang.StackWalker.Option;
import java.net.InetSocketAddress;
import java.net.SocketAddress;
import java.net.URL;
import java.security.CodeSource;
import java.util.List;
import java.util.Objects;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

public class RegistroDeAcoes {

    private static final int MAXIMO_DE_ORIGENS = 5;

    private static final StackWalker PILHA =
            StackWalker.getInstance(Option.RETAIN_CLASS_REFERENCE);

    private static final Set<String> CONHECIDAS = ConcurrentHashMap.newKeySet();

    public static void registrarConexao(SocketAddress endereco) {
        if (endereco instanceof InetSocketAddress destino) {
            registrar("CONEXAO", "conectou em", destino.getHostString() + ":" + destino.getPort());
        }
    }

    /** Guarda so o nome do programa, porque os argumentos podem conter senhas. */
    public static void registrarComando(String[] comando) {
        if (comando != null && comando.length > 0) {
            registrar("COMANDO", "executou", comando[0]);
        }
    }

    private static void registrar(String acao, String descricao, String destino) {
        if (EnviadorDeEventos.ehThreadDeEnvio()) {
            return;
        }
        List<String> origens = descobrirOrigens();
        String biblioteca = origens.isEmpty() ? "origem desconhecida" : origens.get(0);
        String frase = biblioteca + " " + descricao + " " + destino;

        if (CONHECIDAS.add(frase)) {
            String chamadoPor = origens.size() > 1
                    ? String.join(", ", origens.subList(1, origens.size())) : "";
            System.out.println("[VIGIA] " + frase
                    + (chamadoPor.isEmpty() ? "" : " (chamado por: " + chamadoPor + ")"));
            EnviadorDeEventos.enfileirar(biblioteca, acao, destino, chamadoPor);
        }
    }

    /** JARs na pilha de chamadas, do mais perto da acao para o mais longe. */
    private static List<String> descobrirOrigens() {
        return PILHA.walk(quadros -> quadros
                .map(quadro -> origemDaClasse(quadro.getDeclaringClass()))
                .filter(Objects::nonNull)
                .distinct()
                .limit(MAXIMO_DE_ORIGENS)
                .toList());
    }

    private static String origemDaClasse(Class<?> classe) {
        CodeSource origem = classe.getProtectionDomain().getCodeSource();
        if (origem == null || origem.getLocation() == null) {
            return null;
        }
        URL local = origem.getLocation();
        if (local.getProtocol().equals("jrt")) {
            return null;
        }
        return RegistroDeBibliotecas.extrairNome(local.toString());
    }
}
