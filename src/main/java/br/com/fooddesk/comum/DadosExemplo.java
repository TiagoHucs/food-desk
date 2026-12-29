package br.com.fooddesk.comum;

import br.com.fooddesk.cardapio.Categoria;
import br.com.fooddesk.cardapio.Produto;
import br.com.fooddesk.cardapio.ProdutoRepository;
import br.com.fooddesk.estabelecimento.EstabelecimentoService;
import br.com.fooddesk.mesa.Mesa;
import br.com.fooddesk.mesa.MesaRepository;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Component;
import org.springframework.transaction.support.TransactionOperations;

import java.math.BigDecimal;
import java.util.List;
import java.util.stream.IntStream;

/** Preenche o estabelecimento "teste", se vazio, com mesas e cardápio fictícios. Desligue em fooddesk.dados-exemplo. */
@Component
@ConditionalOnProperty("fooddesk.dados-exemplo")
class DadosExemplo implements ApplicationRunner {

    private final MesaRepository mesas;
    private final ProdutoRepository produtos;
    private final EstabelecimentoService estabelecimentos;
    private final TransactionOperations transacao;

    DadosExemplo(MesaRepository mesas, ProdutoRepository produtos, EstabelecimentoService estabelecimentos,
                 TransactionOperations transacao) {
        this.mesas = mesas;
        this.produtos = produtos;
        this.estabelecimentos = estabelecimentos;
        this.transacao = transacao;
    }

    @Override
    public void run(ApplicationArguments args) {
        estabelecimentos.executarComo("teste", () -> transacao.executeWithoutResult(t -> preencher()));
    }

    private void preencher() {
        if (mesas.count() > 0 || produtos.count() > 0) {
            return;
        }
        mesas.saveAll(IntStream.rangeClosed(1, 8).mapToObj(Mesa::new).toList());
        produtos.saveAll(List.of(
                produto("Chopp pilsen 300 ml", Categoria.CERVEJAS, "9.90"),
                produto("Cerveja long neck", Categoria.CERVEJAS, "11.00"),
                produto("Caipirinha de limão", Categoria.DRINKS, "19.90"),
                produto("Gin tônica", Categoria.DRINKS, "26.00"),
                produto("Água mineral", Categoria.SEM_ALCOOL, "5.00"),
                produto("Refrigerante lata", Categoria.SEM_ALCOOL, "7.00"),
                produto("Batata frita", Categoria.PORCOES, "32.00"),
                produto("Frango a passarinho", Categoria.PORCOES, "44.90"),
                produto("X-salada", Categoria.LANCHES, "24.00"),
                produto("Prato executivo", Categoria.PRATOS, "34.90"),
                produto("Pudim", Categoria.SOBREMESAS, "14.00")));
    }

    private static Produto produto(String nome, Categoria categoria, String preco) {
        return new Produto(nome, categoria, new BigDecimal(preco), true);
    }
}
