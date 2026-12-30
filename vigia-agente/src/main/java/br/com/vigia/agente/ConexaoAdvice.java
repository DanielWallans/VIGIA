package br.com.vigia.agente;

import java.net.SocketAddress;

import net.bytebuddy.asm.Advice;

public class ConexaoAdvice {

    @Advice.OnMethodEnter(suppress = Throwable.class)
    public static void aoConectar(@Advice.Argument(0) SocketAddress destino) {
        RegistroDeAcoes.registrarConexao(destino);
    }
}