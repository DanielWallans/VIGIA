package br.com.vigia.agente;

import java.lang.instrument.Instrumentation;

public class AgentePrincipal {

    public static void premain(String argumentos, Instrumentation instrumentacao) {
        System.out.println("[VIGIA] Agente iniciado");

        RegistroDeBibliotecas registro = new RegistroDeBibliotecas();
        instrumentacao.addTransformer(new ObservadorDeClasses(registro));
        InstaladorDeObservadores.instalar(instrumentacao);

        if (argumentos != null && !argumentos.isBlank()) {
            EnviadorDeEventos.iniciar(argumentos.trim(), System.getenv("VIGIA_TOKEN"));
        }

        Runtime.getRuntime().addShutdownHook(new Thread(registro::imprimir));
    }
}
