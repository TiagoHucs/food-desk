package br.com.fooddesk.estabelecimento;

import jakarta.validation.Valid;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

/** Telas de login e cadastro. O envio do login (POST /entrar) e a saída (POST /sair) são do Spring Security. */
@Controller
class AcessoController {

    private final EstabelecimentoService estabelecimentos;

    AcessoController(EstabelecimentoService estabelecimentos) {
        this.estabelecimentos = estabelecimentos;
    }

    @GetMapping("/entrar")
    String entrar(@AuthenticationPrincipal EstabelecimentoLogado logado, @RequestParam(required = false) String erro,
                  @RequestParam(required = false) String saiu, @RequestParam(required = false) String expirou,
                  Model model) {
        if (logado != null) {
            return "redirect:/";
        }
        if (erro != null) {
            model.addAttribute("erro", "Estabelecimento ou senha incorretos.");
        } else if (expirou != null) {
            model.addAttribute("erro", "Sua sessão terminou. Entre de novo e confira a última operação.");
        } else if (saiu != null) {
            model.addAttribute("aviso", "Você saiu.");
        }
        return "acesso/entrar";
    }

    @GetMapping("/cadastro")
    String cadastro(Model model) {
        model.addAttribute("form", new CadastroForm());
        return "acesso/cadastro";
    }

    @PostMapping("/cadastro")
    String cadastrar(@Valid @ModelAttribute("form") CadastroForm form, BindingResult erros,
                     RedirectAttributes redirect) {
        if (!erros.hasErrors() && !estabelecimentos.cadastrar(form.getNome(), form.getSenha())) {
            erros.rejectValue("nome", "repetido", "Já existe um estabelecimento com esse nome.");
        }
        if (erros.hasErrors()) {
            return "acesso/cadastro";
        }
        redirect.addFlashAttribute("aviso", "Estabelecimento criado. Entre com o nome e a senha que você escolheu.");
        return "redirect:/entrar";
    }
}
