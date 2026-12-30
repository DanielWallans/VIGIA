package br.com.vigia.agente;

import java.io.File;
import java.lang.StackWalker.Option;
import java.lang.StackWalker.StackFrame;
import java.net.InetSocketAddress;
import java.net.SocketAddress;
import java.net.URI;
import java.security.CodeSource;
import java.util.List;
import java.util.Locale;
import java.util.Objects;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import java.util.stream.Stream;

public class RegistroDeAcoes {

    private static final int MAXIMO_DE_ORIGENS = 5;

    private static final StackWalker PILHA =
            StackWalker.getInstance(Option.RETAIN_CLASS_REFERENCE);

    private static final Set<String> CONHECIDAS = ConcurrentHashMap.newKeySet();

    private static final String JAR_EXECUTADO = NomeDoProjeto.jarExecutado(System.getProperties());

    public static void registrarConexao(SocketAddress endereco) {
        if (endereco instanceof InetSocketAddress destino) {
            registrar("CONEXAO", "conectou em", destino.getHostString() + ":" + destino.getPort());
        }
    }

    /** Guarda so o nome do programa, porque os argumentos podem conter senhas. */
    public static void registrarComando(String[] comando) {
        if (comando != null && comando.length > 0 && !PILHA.walk(RegistroDeAcoes::abreONavegador)) {
            registrar("COMANDO", "executou", comando[0]);
        }
    }

    /**
     * O Java inicia o navegador quando alguem abre um link, e o link ja foi registrado. So vale se nao
     * houver outro codigo no meio: uma biblioteca nao pode esconder um comando dentro da abertura de um link.
     */
    static boolean abreONavegador(Stream<StackFrame> quadros) {
        return quadros.filter(quadro -> ehAberturaDeLink(quadro) || lerQuadro(quadro) != null)
                .findFirst().filter(RegistroDeAcoes::ehAberturaDeLink).isPresent();
    }

    private static boolean ehAberturaDeLink(StackFrame quadro) {
        return quadro.getClassName().equals("java.awt.Desktop") && quadro.getMethodName().equals("browse");
    }

    /** Links e arquivos que o sistema manda o computador abrir. */
    public static void registrarAbertura(Object alvo) {
        if (alvo instanceof URI link) {
            registrar("LINK", "abriu no navegador", descreverLink(link));
        } else if (alvo instanceof File arquivo) {
            registrar("ARQUIVO", "abriu", descreverArquivo(arquivo));
        }
    }

    /** So o site: o resto do link pode ter telefone, mensagem ou senha. */
    static String descreverLink(URI link) {
        return link.getHost() != null ? link.getHost().toLowerCase(Locale.ROOT) : "link " + link.getScheme();
    }

    /** So o tipo: o nome do arquivo pode ser pessoal, e cada um viraria um alerta diferente. */
    static String descreverArquivo(File arquivo) {
        if (arquivo.isDirectory()) {
            return "uma pasta";
        }
        String nome = arquivo.getName();
        int ponto = nome.lastIndexOf('.');
        return ponto < 0 ? "arquivo sem extensão" : "arquivo " + nome.substring(ponto).toLowerCase(Locale.ROOT);
    }

    private static void registrar(String acao, String descricao, String destino) {
        if (EnviadorDeEventos.ehThreadDeEnvio()) {
            return;
        }
        List<Passo> passos = lerPilha();
        List<String> origens = passos.stream().map(passo -> passo.origem().nome())
                .distinct().limit(MAXIMO_DE_ORIGENS).toList();
        String biblioteca = origens.isEmpty() ? "origem desconhecida" : origens.get(0);
        String frase = biblioteca + " " + descricao + " " + destino;

        if (CONHECIDAS.add(frase)) {
            String chamadoPor = origens.size() > 1
                    ? String.join(", ", origens.subList(1, origens.size())) : "";
            String codigo = escolherCodigo(passos);
            System.out.println("[VIGIA] " + frase
                    + (chamadoPor.isEmpty() ? "" : " (chamado por: " + chamadoPor + ")")
                    + (codigo.isEmpty() ? "" : " em " + codigo));
            EnviadorDeEventos.enfileirar(biblioteca, acao, destino, chamadoPor, codigo);
        }
    }

    /** A linha do proprio sistema ajuda mais; se ele nao estiver na pilha, vale a da biblioteca. */
    static String escolherCodigo(List<Passo> passos) {
        return passos.stream().filter(passo -> passo.origem().doProjeto()).findFirst()
                .or(() -> passos.stream().findFirst())
                .map(Passo::codigo).orElse("");
    }

    /** Um ponto da pilha de chamadas que nao pertence ao Java. */
    record Passo(Origem origem, String codigo) {
    }

    /** Do mais perto da acao para o mais longe. */
    private static List<Passo> lerPilha() {
        return PILHA.walk(quadros -> quadros
                .map(RegistroDeAcoes::lerQuadro)
                .filter(Objects::nonNull)
                .toList());
    }

    private static Passo lerQuadro(StackFrame quadro) {
        CodeSource origem = quadro.getDeclaringClass().getProtectionDomain().getCodeSource();
        if (origem == null || origem.getLocation() == null || origem.getLocation().getProtocol().equals("jrt")) {
            return null;
        }
        return new Passo(Origem.identificar(origem.getLocation().toString(), JAR_EXECUTADO),
                descreverCodigo(quadro.getClassName(), quadro.getMethodName(), quadro.getLineNumber()));
    }

    static String descreverCodigo(String classe, String metodo, int linha) {
        // Dentro de uma lambda, o nome util e o do metodo em que ela foi escrita
        String nome = metodo.replaceFirst("^lambda\\$(.+)\\$\\d+$", "$1");
        return classe + "." + nome + (linha > 0 ? ", linha " + linha : "");
    }
}
