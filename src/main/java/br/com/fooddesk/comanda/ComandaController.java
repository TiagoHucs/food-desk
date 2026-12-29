package br.com.fooddesk.comanda;

import br.com.fooddesk.cardapio.CardapioService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.math.BigDecimal;
import java.util.stream.Collectors;

@Controller
@RequestMapping("/comandas")
class ComandaController {

    private final ComandaService comandas;
    private final CardapioService cardapio;

    ComandaController(ComandaService comandas, CardapioService cardapio) {
        this.comandas = comandas;
        this.cardapio = cardapio;
    }

    @PostMapping
    String abrir(@RequestParam(required = false) Long mesaId, @RequestParam(required = false) String cliente) {
        return "redirect:/comandas/" + comandas.abrir(mesaId, cliente) + "/adicionar";
    }

    @GetMapping("/{id}")
    String detalhe(@PathVariable Long id, Model model) {
        model.addAttribute("comanda", comandas.buscar(id));
        return "comandas/detalhe";
    }

    @GetMapping("/{id}/adicionar")
    String cardapio(@PathVariable Long id, Model model) {
        Comanda comanda = comandas.buscar(id);
        if (!comanda.isAberta()) {
            return "redirect:/comandas/" + id;
        }
        model.addAttribute("comanda", comanda);
        model.addAttribute("cardapio", cardapio.disponivel());
        model.addAttribute("quantidades", comanda.getItens().stream()
                .collect(Collectors.groupingBy(ItemComanda::getProdutoId,
                        Collectors.summingInt(ItemComanda::getQuantidade))));
        return "comandas/adicionar";
    }

    @PostMapping("/{id}/itens")
    String adicionar(@PathVariable Long id, @RequestParam Long produtoId) {
        comandas.adicionar(id, produtoId);
        return "redirect:/comandas/" + id + "/adicionar";
    }

    @PostMapping("/{id}/itens/{itemId}/mais")
    String mais(@PathVariable Long id, @PathVariable Long itemId) {
        comandas.repetirItem(id, itemId);
        return "redirect:/comandas/" + id;
    }

    @PostMapping("/{id}/itens/{itemId}/menos")
    String menos(@PathVariable Long id, @PathVariable Long itemId) {
        comandas.retirarItem(id, itemId);
        return "redirect:/comandas/" + id;
    }

    @GetMapping("/{id}/fechar")
    String conferir(@PathVariable Long id, Model model) {
        Comanda comanda = comandas.buscar(id);
        if (!comanda.isAberta() || comanda.getItens().isEmpty()) {
            return "redirect:/comandas/" + id;
        }
        BigDecimal servico = comandas.calcularServico(comanda);
        model.addAttribute("comanda", comanda);
        model.addAttribute("servicoHabilitado", comandas.isServicoHabilitado());
        model.addAttribute("percentual", comandas.getPercentualServico());
        model.addAttribute("servico", servico);
        model.addAttribute("totalComServico", comanda.getSubtotal().add(servico));
        model.addAttribute("formas", FormaPagamento.values());
        return "comandas/fechar";
    }

    @PostMapping("/{id}/fechar")
    String fechar(@PathVariable Long id, @RequestParam FormaPagamento formaPagamento,
                  @RequestParam(defaultValue = "false") boolean cobrarServico,
                  @RequestParam BigDecimal subtotalConferido, RedirectAttributes redirect) {
        comandas.fechar(id, formaPagamento, cobrarServico, subtotalConferido);
        redirect.addFlashAttribute("aviso", "Comanda fechada.");
        return "redirect:/comandas/" + id;
    }

    @PostMapping("/{id}/descartar")
    String descartar(@PathVariable Long id, RedirectAttributes redirect) {
        String caminho = comandas.descartar(id);
        redirect.addFlashAttribute("aviso", "Comanda descartada.");
        return "redirect:" + caminho;
    }
}
