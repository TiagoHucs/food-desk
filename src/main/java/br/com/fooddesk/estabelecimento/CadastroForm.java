package br.com.fooddesk.estabelecimento;

import jakarta.validation.constraints.AssertTrue;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

import java.nio.charset.StandardCharsets;

public class CadastroForm {

    private static final int LIMITE_BCRYPT = 72;

    @NotBlank(message = "Informe o nome do estabelecimento.")
    @Size(max = 60, message = "Use no máximo 60 caracteres.")
    private String nome;

    @Size(min = 8, message = "Use pelo menos 8 caracteres.")
    private String senha = "";

    private String confirmacao = "";

    @AssertTrue(message = "Use uma senha mais curta.")
    public boolean isTamanhoAceito() {
        return senha == null || senha.getBytes(StandardCharsets.UTF_8).length <= LIMITE_BCRYPT;
    }

    @AssertTrue(message = "As senhas não são iguais.")
    public boolean isConfirmada() {
        return senha != null && senha.equals(confirmacao);
    }

    public String getNome() {
        return nome;
    }

    public void setNome(String nome) {
        this.nome = nome;
    }

    public String getSenha() {
        return senha;
    }

    public void setSenha(String senha) {
        this.senha = senha;
    }

    public String getConfirmacao() {
        return confirmacao;
    }

    public void setConfirmacao(String confirmacao) {
        this.confirmacao = confirmacao;
    }
}
