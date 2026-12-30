package br.com.vigia.agente;

import net.bytebuddy.asm.Advice;

public class AberturaAdvice {

    @Advice.OnMethodEnter(suppress = Throwable.class)
    public static void aoAbrir(@Advice.Argument(0) Object alvo) {
        RegistroDeAcoes.registrarAbertura(alvo);
    }
}
