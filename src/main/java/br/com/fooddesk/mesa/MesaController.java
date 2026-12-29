package br.com.fooddesk.mesa;

import br.com.fooddesk.comanda.ComandaService;
import br.com.fooddesk.estabelecimento.EstabelecimentoLogado;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
class MesaController {

    private final MesaService mesas;
    private final ComandaService comandas;

    MesaController(MesaService mesas, ComandaService comandas) {
        this.mesas = mesas;
        this.comandas = comandas;
    }

    @GetMapping("/")
    String salao(@AuthenticationPrincipal EstabelecimentoLogado logado, Model model) {
        model.addAttribute("estabelecimento", logado.getNome());
        model.addAttribute("mesas", mesas.salao());
        model.addAttribute("balcao", comandas.abertasNoBalcao());
        return "mesas/salao";
    }

    @GetMapping("/mesas/{id}")
    String detalhe(@PathVariable Long id, Model model) {
        model.addAttribute("mesa", mesas.buscar(id));
        model.addAttribute("comandas", comandas.abertasNaMesa(id));
        return "mesas/detalhe";
    }

    @GetMapping("/balcao")
    String balcao(Model model) {
        model.addAttribute("comandas", comandas.abertasNoBalcao());
        return "mesas/detalhe";
    }

    @PostMapping("/mesas")
    String adicionar(RedirectAttributes redirect) {
        Mesa mesa = mesas.adicionar();
        redirect.addFlashAttribute("aviso", "Mesa " + mesa.getNumero() + " adicionada.");
        return "redirect:/";
    }

    @PostMapping("/mesas/{id}/remover")
    String remover(@PathVariable Long id, RedirectAttributes redirect) {
        mesas.remover(id);
        redirect.addFlashAttribute("aviso", "Mesa removida.");
        return "redirect:/";
    }
}
