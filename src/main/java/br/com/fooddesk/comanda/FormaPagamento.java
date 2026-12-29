package br.com.fooddesk.comanda;

public enum FormaPagamento {
    PIX("Pix"),
    CREDITO("Crédito"),
    DEBITO("Débito"),
    DINHEIRO("Dinheiro");

    private final String rotulo;

    FormaPagamento(String rotulo) {
        this.rotulo = rotulo;
    }

    public String getRotulo() {
        return rotulo;
    }
}
