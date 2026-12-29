package br.com.fooddesk.comum;

/** Operação recusada por uma regra do negócio. A mensagem é exibida na tela indicada em {@code voltarPara}. */
public class RegraException extends RuntimeException {

    private final String voltarPara;

    public RegraException(String mensagem, String voltarPara) {
        super(mensagem);
        this.voltarPara = voltarPara;
    }

    public String getVoltarPara() {
        return voltarPara;
    }
}
