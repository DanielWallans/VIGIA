package br.com.vigia.agente;

import java.lang.instrument.ClassFileTransformer;
import java.security.CodeSource;
import java.security.ProtectionDomain;

public class ObservadorDeClasses implements ClassFileTransformer {

    private final RegistroDeBibliotecas registro;

    public ObservadorDeClasses(RegistroDeBibliotecas registro) {
        this.registro = registro;
    }

    @Override
    public byte[] transform(ClassLoader loader, String nomeDaClasse, Class<?> classe,
                            ProtectionDomain dominio, byte[] bytecode) {
        if (dominio != null) {
            CodeSource origem = dominio.getCodeSource();
            if (origem != null && origem.getLocation() != null) {
                registro.registrar(origem.getLocation());
            }
        }
        return null;
    }
}
