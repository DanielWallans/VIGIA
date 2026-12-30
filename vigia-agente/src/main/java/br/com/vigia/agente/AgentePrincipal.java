package br.com.vigia.agente;

import java.lang.instrument.Instrumentation;

public class AgentePrincipal {

    private static final long ESPERA_AO_FECHAR = 2000;

    public static void premain(String argumentos, Instrumentation instrumentacao) {
        String projeto = NomeDoProjeto.descobrir(System.getProperties());
        System.out.println("[VIGIA] Agente iniciado no projeto " + projeto);

        RegistroDeBibliotecas registro = new RegistroDeBibliotecas();
        instrumentacao.addTransformer(new ObservadorDeClasses(registro));
        InstaladorDeObservadores.instalar(instrumentacao);

        if (argumentos != null && !argumentos.isBlank()) {
            EnviadorDeEventos.iniciar(argumentos.trim(), System.getenv("VIGIA_TOKEN"), projeto);
        }

        Runtime.getRuntime().addShutdownHook(new Thread(() -> {
            registro.imprimir();
            EnviadorDeEventos.esperarEnvio(ESPERA_AO_FECHAR);
        }));
    }
}
