package br.com.fooddesk.comum;

import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@ControllerAdvice
class TratadorDeErros {

    @ExceptionHandler(RegraException.class)
    String regra(RegraException e, RedirectAttributes redirect) {
        redirect.addFlashAttribute("erro", e.getMessage());
        return "redirect:" + e.getVoltarPara();
    }
}
