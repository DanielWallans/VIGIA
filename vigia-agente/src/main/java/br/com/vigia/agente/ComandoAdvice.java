package br.com.vigia.agente;

import net.bytebuddy.asm.Advice;

public class ComandoAdvice {

    @Advice.OnMethodEnter(suppress = Throwable.class)
    public static void aoExecutar(@Advice.Argument(0) String[] comando) {
        RegistroDeAcoes.registrarComando(comando);
    }
}
