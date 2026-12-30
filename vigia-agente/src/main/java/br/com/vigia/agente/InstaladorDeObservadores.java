package br.com.vigia.agente;

import static net.bytebuddy.matcher.ElementMatchers.named;
import static net.bytebuddy.matcher.ElementMatchers.namedOneOf;
import static net.bytebuddy.matcher.ElementMatchers.none;
import static net.bytebuddy.matcher.ElementMatchers.takesArgument;
import static net.bytebuddy.matcher.ElementMatchers.takesArguments;

import java.lang.instrument.Instrumentation;
import java.net.SocketAddress;

import net.bytebuddy.agent.builder.AgentBuilder;
import net.bytebuddy.asm.Advice;

public class InstaladorDeObservadores {

    public static void instalar(Instrumentation instrumentacao) {
        new AgentBuilder.Default()
                .disableClassFormatChanges()
                .with(AgentBuilder.RedefinitionStrategy.RETRANSFORMATION)
                // Sem repetir a varredura, classes carregadas durante a instalacao escapam (ex.: Socket)
                .with(AgentBuilder.RedefinitionStrategy.DiscoveryStrategy.Reiterating.INSTANCE)
                .with(AgentBuilder.Listener.StreamWriting.toSystemError().withErrorsOnly())
                .ignore(none())
                .type(named("java.net.Socket").or(named("sun.nio.ch.SocketChannelImpl")))
                .transform((builder, tipo, loader, modulo, dominio) -> builder
                        .visit(Advice.to(ConexaoAdvice.class)
                                .on(named("connect").and(takesArgument(0, SocketAddress.class)))))
                .type(named("java.lang.ProcessImpl"))
                .transform((builder, tipo, loader, modulo, dominio) -> builder
                        .visit(Advice.to(ComandoAdvice.class)
                                .on(named("start").and(takesArgument(0, String[].class)))))
                .type(named("java.awt.Desktop"))
                .transform((builder, tipo, loader, modulo, dominio) -> builder
                        .visit(Advice.to(AberturaAdvice.class)
                                .on(namedOneOf("browse", "open", "edit", "print", "mail").and(takesArguments(1)))))
                .installOn(instrumentacao);
    }
}
