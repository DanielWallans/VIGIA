package br.com.vigia.agente;

import static net.bytebuddy.matcher.ElementMatchers.named;
import static net.bytebuddy.matcher.ElementMatchers.none;
import static net.bytebuddy.matcher.ElementMatchers.takesArgument;

import java.lang.instrument.Instrumentation;
import java.net.SocketAddress;

import net.bytebuddy.agent.builder.AgentBuilder;
import net.bytebuddy.asm.Advice;

public class InstaladorDeRede {

    public static void instalar(Instrumentation instrumentacao) {
        new AgentBuilder.Default()
                .disableClassFormatChanges()
                .with(AgentBuilder.RedefinitionStrategy.RETRANSFORMATION)
                .with(AgentBuilder.RedefinitionStrategy.DiscoveryStrategy.Reiterating.INSTANCE)
                .with(AgentBuilder.Listener.StreamWriting.toSystemError().withErrorsOnly())
                .ignore(none())
                .type(named("java.net.Socket")
                        .or(named("sun.nio.ch.SocketChannelImpl")))
                .transform((builder, tipo, loader, modulo, dominio) -> builder
                        .visit(Advice.to(ConexaoAdvice.class)
                                .on(named("connect")
                                        .and(takesArgument(0, SocketAddress.class)))))
                .installOn(instrumentacao);
    }
}