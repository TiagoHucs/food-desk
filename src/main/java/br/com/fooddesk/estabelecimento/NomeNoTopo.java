package br.com.fooddesk.estabelecimento;

import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ModelAttribute;

/** Deixa o nome do estabelecimento logado disponível para o topo de todas as telas. */
@ControllerAdvice
class NomeNoTopo {

    @ModelAttribute("estabelecimento")
    String estabelecimento(@AuthenticationPrincipal EstabelecimentoLogado logado) {
        return logado == null ? null : logado.getNome();
    }
}
