package br.com.vigia.api;

import java.util.List;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
public class PainelController {

    private final ComportamentoRepository repositorio;
    private final AnalisadorDeComportamento analisador;
    private final ModoDoProjeto modo;

    public PainelController(ComportamentoRepository repositorio, AnalisadorDeComportamento analisador,
                            ModoDoProjeto modo) {
        this.repositorio = repositorio;
        this.analisador = analisador;
        this.modo = modo;
    }

    @GetMapping("/")
    public String mostrar(@RequestParam(name = "projeto", required = false) String pedido, Model tela) {
        List<ResumoDoProjeto> projetos = repositorio.resumirProjetos();
        String projeto = ResumoDoProjeto.escolher(projetos, pedido).map(ResumoDoProjeto::nome).orElse(null);
        long todos = projetos.stream().mapToLong(ResumoDoProjeto::alertas).sum();
        List<ItemDoPainel> alertas = converter(
                repositorio.findByProjetoAndSituacaoOrderByIdDesc(projeto, Situacao.ALERTA));

        tela.addAttribute("projetos", projetos);
        tela.addAttribute("projeto", projeto);
        tela.addAttribute("aprendendo", modo.estaAprendendo(projeto));
        tela.addAttribute("alertas", alertas);
        tela.addAttribute("todosOsAlertas", todos);
        tela.addAttribute("alertasEmOutros", todos - alertas.size());
        tela.addAttribute("bibliotecas", BibliotecaNoPainel.agrupar(
                converter(repositorio.findByProjetoOrderByBibliotecaAscIdAsc(projeto))));
        return "painel";
    }

    @GetMapping("/entrar")
    public String entrar() {
        return "entrar";
    }

    @PostMapping("/painel/alertas/{id}/aprovar")
    public String aprovar(@PathVariable("id") Long id,
                          @RequestParam(name = "projeto", required = false) String projeto, RedirectAttributes aviso) {
        return voltar(projeto, aviso, analisador.aprovar(id)
                .map(c -> "Aprovado: " + c.getBiblioteca() + " " + c.getVersao() + " " + c.descreverAcao() + " "
                        + c.getDestino() + ".")
                .orElse("Esse alerta não existe mais."));
    }

    @PostMapping("/painel/modo")
    public String mudarModo(@RequestParam("projeto") String projeto, @RequestParam("aprendendo") boolean aprendendo,
                            RedirectAttributes aviso) {
        if (!repositorio.existsByProjeto(projeto)) {
            return voltar(null, aviso, "Esse projeto não existe mais.");
        }
        modo.mudar(projeto, aprendendo);
        return voltar(projeto, aviso, aprendendo
                ? projeto + " voltou a aprender. O que acontecer agora vira normal."
                : "Vigiando " + projeto + ". Qualquer novidade vira alerta.");
    }

    private static String voltar(String projeto, RedirectAttributes aviso, String mensagem) {
        aviso.addFlashAttribute("mensagem", mensagem);
        if (projeto != null) {
            aviso.addAttribute("projeto", projeto);
        }
        return "redirect:/";
    }

    private static List<ItemDoPainel> converter(List<Comportamento> comportamentos) {
        return comportamentos.stream().map(ItemDoPainel::de).toList();
    }
}
