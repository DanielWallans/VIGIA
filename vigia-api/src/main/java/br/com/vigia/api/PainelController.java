package br.com.vigia.api;

import java.util.List;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
public class PainelController {

    private final ComportamentoRepository repositorio;
    private final AnalisadorDeComportamento analisador;

    public PainelController(ComportamentoRepository repositorio, AnalisadorDeComportamento analisador) {
        this.repositorio = repositorio;
        this.analisador = analisador;
    }

    @GetMapping("/")
    public String mostrar(Model tela) {
        tela.addAttribute("aprendendo", analisador.isAprendendo());
        tela.addAttribute("alertas",
                converter(repositorio.findBySituacaoOrderByIdDesc(Situacao.ALERTA)));
        tela.addAttribute("bibliotecas", BibliotecaNoPainel.agrupar(
                converter(repositorio.findAllByOrderByBibliotecaAscIdAsc())));
        return "painel";
    }

    @GetMapping("/entrar")
    public String entrar() {
        return "entrar";
    }

    @PostMapping("/painel/alertas/{id}/aprovar")
    public String aprovar(@PathVariable("id") Long id, RedirectAttributes aviso) {
        String mensagem = analisador.aprovar(id)
                .map(c -> "Aprovado: " + c.getBiblioteca() + " " + c.getVersao() + " " + c.descreverAcao() + " " + c.getDestino()
                        + ".")
                .orElse("Esse alerta não existe mais.");
        aviso.addFlashAttribute("mensagem", mensagem);
        return "redirect:/";
    }

    private List<ItemDoPainel> converter(List<Comportamento> comportamentos) {
        return comportamentos.stream().map(ItemDoPainel::de).toList();
    }
}
