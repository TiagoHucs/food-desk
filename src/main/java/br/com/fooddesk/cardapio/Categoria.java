package br.com.fooddesk.cardapio;

/** A ordem declarada aqui é a ordem em que as categorias aparecem no cardápio. */
public enum Categoria {
    CERVEJAS("Cervejas"),
    DRINKS("Drinks"),
    SEM_ALCOOL("Sem álcool"),
    PORCOES("Porções"),
    LANCHES("Lanches"),
    PRATOS("Pratos"),
    SOBREMESAS("Sobremesas"),
    OUTROS("Outros");

    private final String rotulo;

    Categoria(String rotulo) {
        this.rotulo = rotulo;
    }

    public String getRotulo() {
        return rotulo;
    }
}
