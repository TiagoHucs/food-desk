package br.com.fooddesk.mesa;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/** Situação de uma mesa no salão. {@code desde} é nulo quando ela está livre. */
public record MesaResumo(Long id, int numero, int comandas, BigDecimal total, LocalDateTime desde) {

    public boolean ocupada() {
        return comandas > 0;
    }
}
