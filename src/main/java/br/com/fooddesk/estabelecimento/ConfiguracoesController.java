package br.com.fooddesk.estabelecimento;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.math.BigDecimal;

@Controller
@RequestMapping("/configuracoes")
class ConfiguracoesController {

    private final EstabelecimentoService estabelecimentos;
    private final BigDecimal percentualServico;

    ConfiguracoesController(EstabelecimentoService estabelecimentos,
                            @Value("${fooddesk.taxa-servico}") BigDecimal percentualServico) {
        this.estabelecimentos = estabelecimentos;
        this.percentualServico = percentualServico;
    }

    @GetMapping
    String mostrar(Model model) {
        model.addAttribute("taxaServicoHabilitada", estabelecimentos.isTaxaServicoHabilitada());
        model.addAttribute("percentual", percentualServico);
        return "configuracoes";
    }

    /** Caixa desmarcada não é enviada pelo navegador, por isso o padrão é falso. */
    @PostMapping
    String salvar(@RequestParam(defaultValue = "false") boolean taxaServicoHabilitada, RedirectAttributes redirect) {
        estabelecimentos.habilitarTaxaServico(taxaServicoHabilitada);
        redirect.addFlashAttribute("aviso",
                taxaServicoHabilitada ? "Taxa de serviço habilitada." : "Taxa de serviço desabilitada.");
        return "redirect:/configuracoes";
    }
}
