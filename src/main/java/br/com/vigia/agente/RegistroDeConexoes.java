package br.com.vigia.agente;

import java.lang.StackWalker.Option;
import java.net.InetSocketAddress;
import java.net.SocketAddress;
import java.net.URL;
import java.security.CodeSource;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

public class RegistroDeConexoes {

    private static final StackWalker PILHA =
            StackWalker.getInstance(Option.RETAIN_CLASS_REFERENCE);

    private static final Set<String> CONEXOES = ConcurrentHashMap.newKeySet();

    public static void registrar(SocketAddress endereco) {
        if (EnviadorDeEventos.ehThreadDeEnvio()) {
            return;
        }
        if (endereco instanceof InetSocketAddress destino) {
            String biblioteca = descobrirBiblioteca();
            String local = destino.getHostString() + ":" + destino.getPort();
            String conexao = biblioteca + " conectou em " + local;

            if (CONEXOES.add(conexao)) {
                System.out.println("[VIGIA] " + conexao);
                EnviadorDeEventos.enfileirar(biblioteca, "CONEXAO", local);
            }
        }
    }

    private static String descobrirBiblioteca() {
        return PILHA.walk(quadros -> quadros
                .map(quadro -> origemDaClasse(quadro.getDeclaringClass()))
                .filter(origem -> origem != null)
                .findFirst()
                .orElse("origem desconhecida"));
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