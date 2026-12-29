package br.com.fooddesk.estabelecimento;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;

import java.util.Locale;

/** Bar ou restaurante. Mesas, cardápio e comandas pertencem sempre a um estabelecimento. */
@Entity
public class Estabelecimento {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String nome;

    /** Nome normalizado, para que "Bar do Zé" e " bar do zé" sejam o mesmo acesso. */
    private String login;

    private String senhaHash;

    private boolean taxaServicoHabilitada = true;

    protected Estabelecimento() {
    }

    Estabelecimento(String nome, String senhaHash) {
        this.nome = limpar(nome);
        this.login = login(nome);
        this.senhaHash = senhaHash;
    }

    static String login(String nome) {
        return limpar(nome).toLowerCase(Locale.ROOT);
    }

    private static String limpar(String nome) {
        return nome.strip().replaceAll("\\s+", " ");
    }

    public Long getId() {
        return id;
    }

    public String getNome() {
        return nome;
    }

    String getLogin() {
        return login;
    }

    String getSenhaHash() {
        return senhaHash;
    }

    boolean isTaxaServicoHabilitada() {
        return taxaServicoHabilitada;
    }

    void setTaxaServicoHabilitada(boolean taxaServicoHabilitada) {
        this.taxaServicoHabilitada = taxaServicoHabilitada;
    }
}
