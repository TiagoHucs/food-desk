package br.com.fooddesk.cardapio;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

import java.math.BigDecimal;

/** O preço chega como texto para aceitar tanto "12,50" quanto "12.50", conforme o teclado do celular. */
public class ProdutoForm {

    @NotBlank(message = "Informe o nome do produto.")
    @Size(max = 80, message = "Use no máximo 80 caracteres.")
    private String nome;

    @NotNull(message = "Escolha uma categoria.")
    private Categoria categoria;

    @NotNull(message = "Informe o preço.")
    @Pattern(regexp = "\\s*\\d{1,6}([.,]\\d{1,2})?\\s*", message = "Informe o preço no formato 12,50.")
    private String preco;

    private boolean disponivel = true;

    static ProdutoForm de(Produto produto) {
        ProdutoForm form = new ProdutoForm();
        form.nome = produto.getNome();
        form.categoria = produto.getCategoria();
        form.preco = produto.getPreco().toPlainString().replace('.', ',');
        form.disponivel = produto.isDisponivel();
        return form;
    }

    BigDecimal precoDecimal() {
        return new BigDecimal(preco.trim().replace(',', '.')).setScale(2);
    }

    public String getNome() {
        return nome;
    }

    public void setNome(String nome) {
        this.nome = nome;
    }

    public Categoria getCategoria() {
        return categoria;
    }

    public void setCategoria(Categoria categoria) {
        this.categoria = categoria;
    }

    public String getPreco() {
        return preco;
    }

    public void setPreco(String preco) {
        this.preco = preco;
    }

    public boolean isDisponivel() {
        return disponivel;
    }

    public void setDisponivel(boolean disponivel) {
        this.disponivel = disponivel;
    }
}
