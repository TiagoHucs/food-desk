package br.com.fooddesk.comanda;

import br.com.fooddesk.cardapio.Produto;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.ManyToOne;

import java.math.BigDecimal;

/** Guarda nome e preço do momento do pedido: mudar o cardápio não altera comandas já lançadas. */
@Entity
public class ItemComanda {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    private Comanda comanda;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    private Produto produto;

    private String nomeProduto;

    private BigDecimal precoUnitario;

    private int quantidade;

    protected ItemComanda() {
    }

    ItemComanda(Comanda comanda, Produto produto) {
        this.comanda = comanda;
        this.produto = produto;
        this.nomeProduto = produto.getNome();
        this.precoUnitario = produto.getPreco();
        this.quantidade = 1;
    }

    boolean mesmoProdutoEPreco(Produto outro) {
        return produto.getId().equals(outro.getId())
                && nomeProduto.equals(outro.getNome())
                && precoUnitario.compareTo(outro.getPreco()) == 0;
    }

    void somar(int delta) {
        quantidade += delta;
    }

    public Long getId() {
        return id;
    }

    public Long getProdutoId() {
        return produto.getId();
    }

    public String getNomeProduto() {
        return nomeProduto;
    }

    public BigDecimal getPrecoUnitario() {
        return precoUnitario;
    }

    public int getQuantidade() {
        return quantidade;
    }

    public BigDecimal getTotal() {
        return precoUnitario.multiply(BigDecimal.valueOf(quantidade));
    }
}
