package br.com.vigia.api;

import java.nio.charset.StandardCharsets;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.ContentDisposition;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

/** A pagina que entrega pronto o que e preciso para ligar o agente em um projeto. */
@Controller
public class LigarController {

    private static final String ARQUIVO_PADRAO = "run.bat";

    private final boolean pedeToken;

    public LigarController(@Value("${vigia.token}") String token) {
        this.pedeToken = !token.isBlank();
    }

    @GetMapping("/ligar")
    public String mostrar(@RequestParam(name = "nome", defaultValue = "") String nome,
                          @RequestParam(name = "arquivo", defaultValue = ARQUIVO_PADRAO) String arquivo, Model tela) {
        String projeto = LigacaoDeProjeto.simplificar(nome);
        boolean arquivoAceito = LigacaoDeProjeto.aceita(arquivo.strip());
        tela.addAttribute("nome", projeto.isEmpty() ? nome : projeto);
        tela.addAttribute("arquivo", arquivo.strip());
        tela.addAttribute("pedeToken", pedeToken);
        tela.addAttribute("agente", LigacaoDeProjeto.AGENTE);
        if (!nome.isBlank() && projeto.isEmpty()) {
            tela.addAttribute("erro", "Use pelo menos uma letra ou número no nome.");
        } else if (!arquivoAceito) {
            tela.addAttribute("erro", "O arquivo precisa terminar em .bat, .cmd ou .jar, sem a pasta e sem acentos.");
        } else if (!projeto.isEmpty()) {
            tela.addAttribute("ligacao", new LigacaoDeProjeto(projeto, arquivo.strip(), enderecoDaApi()));
        }
        return "ligar";
    }

    @GetMapping("/ligar/iniciador")
    public ResponseEntity<byte[]> baixar(@RequestParam("nome") String nome, @RequestParam("arquivo") String arquivo) {
        String projeto = LigacaoDeProjeto.simplificar(nome);
        if (projeto.isEmpty() || !LigacaoDeProjeto.aceita(arquivo)) {
            return ResponseEntity.badRequest().build();
        }
        String iniciador = new LigacaoDeProjeto(projeto, arquivo, enderecoDaApi()).iniciador();
        return ResponseEntity.ok()
                .contentType(MediaType.APPLICATION_OCTET_STREAM)
                .header(HttpHeaders.CONTENT_DISPOSITION, ContentDisposition.attachment()
                        .filename("abrir-com-vigia.bat").build().toString())
                .body(iniciador.getBytes(StandardCharsets.US_ASCII));
    }

    /** O mesmo endereco em que a pessoa abriu o painel. */
    private static String enderecoDaApi() {
        return ServletUriComponentsBuilder.fromCurrentContextPath().build().toUriString();
    }
}
