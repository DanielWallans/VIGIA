package br.com.vigia.api;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

/** A pagina para renomear ou apagar um projeto. */
@Controller
public class AjustesController {

    private final CadastroDeProjetos cadastro;
    private final ComportamentoRepository comportamentos;

    public AjustesController(CadastroDeProjetos cadastro, ComportamentoRepository comportamentos) {
        this.cadastro = cadastro;
        this.comportamentos = comportamentos;
    }

    @GetMapping("/ajustes")
    public String mostrar(@RequestParam("projeto") String projeto, Model tela) {
        if (!comportamentos.existsByProjeto(projeto)) {
            return "redirect:/";
        }
        tela.addAttribute("projeto", projeto);
        tela.addAttribute("semNome", projeto.equals(Projeto.SEM_NOME));
        return "ajustes";
    }

    @PostMapping("/ajustes/renomear")
    public String renomear(@RequestParam("projeto") String projeto, @RequestParam("nome") String nome,
                           RedirectAttributes aviso) {
        return cadastro.renomear(projeto, nome).map(motivo -> {
            aviso.addFlashAttribute("erro", motivo);
            aviso.addAttribute("projeto", projeto);
            return "redirect:/ajustes";
        }).orElseGet(() -> {
            aviso.addFlashAttribute("mensagem", projeto + " agora se chama " + nome.strip() + ".");
            aviso.addAttribute("projeto", nome.strip());
            return "redirect:/";
        });
    }

    @PostMapping("/ajustes/apagar")
    public String apagar(@RequestParam("projeto") String projeto, RedirectAttributes aviso) {
        aviso.addFlashAttribute("mensagem", cadastro.apagar(projeto)
                ? "Projeto " + projeto + " apagado." : "Esse projeto não existe mais.");
        return "redirect:/";
    }
}
