package br.com.fooddesk.cardapio;

import jakarta.validation.Valid;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/cardapio")
class CardapioController {

    private final CardapioService cardapio;

    CardapioController(CardapioService cardapio) {
        this.cardapio = cardapio;
    }

    @ModelAttribute("categorias")
    Categoria[] categorias() {
        return Categoria.values();
    }

    @GetMapping
    String listar(Model model) {
        model.addAttribute("cardapio", cardapio.completo());
        return "cardapio/lista";
    }

    @GetMapping("/novo")
    String novo(Model model) {
        model.addAttribute("form", new ProdutoForm());
        return "cardapio/formulario";
    }

    @PostMapping("/novo")
    String criar(@Valid @ModelAttribute("form") ProdutoForm form, BindingResult erros, RedirectAttributes redirect) {
        if (erros.hasErrors()) {
            return "cardapio/formulario";
        }
        cardapio.criar(form);
        redirect.addFlashAttribute("aviso", "Produto adicionado ao cardápio.");
        return "redirect:/cardapio";
    }

    @GetMapping("/{id}")
    String editar(@PathVariable Long id, Model model) {
        model.addAttribute("form", ProdutoForm.de(cardapio.buscar(id)));
        model.addAttribute("produtoId", id);
        return "cardapio/formulario";
    }

    @PostMapping("/{id}")
    String alterar(@PathVariable Long id, @Valid @ModelAttribute("form") ProdutoForm form, BindingResult erros,
                   Model model, RedirectAttributes redirect) {
        if (erros.hasErrors()) {
            model.addAttribute("produtoId", id);
            return "cardapio/formulario";
        }
        cardapio.alterar(id, form);
        redirect.addFlashAttribute("aviso", "Produto atualizado.");
        return "redirect:/cardapio";
    }
}
