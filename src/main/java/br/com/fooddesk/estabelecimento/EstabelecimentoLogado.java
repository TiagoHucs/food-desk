package br.com.fooddesk.estabelecimento;

import org.springframework.security.core.userdetails.User;

import java.util.List;

/** Quem está usando o sistema nesta sessão. */
public class EstabelecimentoLogado extends User {

    private static final long serialVersionUID = 1L;

    private final Long id;
    private final String nome;

    EstabelecimentoLogado(Estabelecimento estabelecimento) {
        super(estabelecimento.getLogin(), estabelecimento.getSenhaHash(), List.of());
        this.id = estabelecimento.getId();
        this.nome = estabelecimento.getNome();
    }

    public Long getId() {
        return id;
    }

    public String getNome() {
        return nome;
    }
}
