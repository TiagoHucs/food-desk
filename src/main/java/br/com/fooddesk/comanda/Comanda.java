package br.com.fooddesk.comanda;

import br.com.fooddesk.cardapio.Produto;
import br.com.fooddesk.mesa.Mesa;
import jakarta.persistence.CascadeType;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToMany;
import jakarta.persistence.OrderBy;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.annotations.TenantId;
import org.hibernate.type.SqlTypes;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/** Conta de um cliente ou grupo. Sem mesa, é uma comanda de balcão. */
@Entity
public class Comanda {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @TenantId
    private Long estabelecimentoId;

    @ManyToOne(fetch = FetchType.LAZY)
    private Mesa mesa;

    private String cliente;

    @Enumerated(EnumType.STRING)
    @JdbcTypeCode(SqlTypes.VARCHAR)
    private StatusComanda status = StatusComanda.ABERTA;

    private LocalDateTime abertaEm = LocalDateTime.now();

    private LocalDateTime fechadaEm;

    @Enumerated(EnumType.STRING)
    @JdbcTypeCode(SqlTypes.VARCHAR)
    private FormaPagamento formaPagamento;

    private BigDecimal taxaServico;

    private BigDecimal total;

    @OneToMany(mappedBy = "comanda", cascade = CascadeType.ALL, orphanRemoval = true)
    @OrderBy("id")
    private List<ItemComanda> itens = new ArrayList<>();

    protected Comanda() {
    }

    Comanda(Mesa mesa, String cliente) {
        this.mesa = mesa;
        this.cliente = cliente;
    }

    void adicionar(Produto produto) {
        itens.stream().filter(i -> i.mesmoProdutoEPreco(produto)).findFirst()
                .ifPresentOrElse(i -> i.somar(1), () -> itens.add(new ItemComanda(this, produto)));
    }

    /** Devolve falso se o item já não está na comanda. */
    boolean retirarUm(Long itemId) {
        return itens.stream().filter(i -> i.getId().equals(itemId)).findFirst().map(item -> {
            item.somar(-1);
            if (item.getQuantidade() == 0) {
                itens.remove(item);
            }
            return true;
        }).orElse(false);
    }

    boolean repetirUm(Long itemId) {
        return itens.stream().filter(i -> i.getId().equals(itemId)).findFirst().map(item -> {
            item.somar(1);
            return true;
        }).orElse(false);
    }

    void fechar(FormaPagamento formaPagamento, BigDecimal taxaServico) {
        this.formaPagamento = formaPagamento;
        this.taxaServico = taxaServico;
        this.total = getSubtotal().add(taxaServico);
        this.fechadaEm = LocalDateTime.now();
        this.status = StatusComanda.FECHADA;
    }

    public boolean isAberta() {
        return status == StatusComanda.ABERTA;
    }

    public BigDecimal getSubtotal() {
        return itens.stream().map(ItemComanda::getTotal).reduce(BigDecimal.ZERO.setScale(2), BigDecimal::add);
    }

    public int getQuantidadeItens() {
        return itens.stream().mapToInt(ItemComanda::getQuantidade).sum();
    }

    /** Nome do cliente ou, na falta dele, o número da comanda. */
    public String getTitulo() {
        return cliente != null ? cliente : "Comanda " + id;
    }

    public String getLocal() {
        return mesa != null ? "Mesa " + mesa.getNumero() : "Balcão";
    }

    public String getCaminhoLocal() {
        return mesa != null ? "/mesas/" + mesa.getId() : "/balcao";
    }

    public Long getId() {
        return id;
    }

    public Mesa getMesa() {
        return mesa;
    }

    public LocalDateTime getAbertaEm() {
        return abertaEm;
    }

    public LocalDateTime getFechadaEm() {
        return fechadaEm;
    }

    public FormaPagamento getFormaPagamento() {
        return formaPagamento;
    }

    public BigDecimal getTaxaServico() {
        return taxaServico;
    }

    public BigDecimal getTotal() {
        return total;
    }

    public List<ItemComanda> getItens() {
        return itens;
    }
}
