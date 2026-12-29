package br.com.fooddesk;

import br.com.fooddesk.cardapio.Categoria;
import br.com.fooddesk.cardapio.Produto;
import br.com.fooddesk.cardapio.ProdutoRepository;
import br.com.fooddesk.comanda.ComandaRepository;
import br.com.fooddesk.comanda.ComandaService;
import br.com.fooddesk.estabelecimento.EstabelecimentoService;
import br.com.fooddesk.mesa.MesaRepository;
import br.com.fooddesk.mesa.MesaService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.mock.web.MockHttpSession;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.request.MockHttpServletRequestBuilder;
import org.springframework.test.web.servlet.request.MockMvcRequestBuilders;

import java.math.BigDecimal;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.not;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.user;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.redirectedUrl;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
class EstabelecimentoTests {

    private static final String OUTRO = "Bar do Zé";

    @Autowired MockMvc mvc;
    @Autowired EstabelecimentoService estabelecimentos;
    @Autowired ProdutoRepository produtos;
    @Autowired MesaRepository mesas;
    @Autowired ComandaRepository comandas;
    @Autowired MesaService mesaService;
    @Autowired ComandaService comandaService;

    Long mesa;
    Long produto;
    Long comanda;
    Long item;

    @BeforeEach
    void preparar() {
        estabelecimentos.cadastrar(OUTRO, "segredo-do-ze");
        for (String nome : List.of("teste", OUTRO)) {
            estabelecimentos.executarComo(nome, () -> {
                comandas.deleteAll();
                mesas.deleteAll();
                produtos.deleteAll();
                estabelecimentos.habilitarTaxaServico(true);
            });
        }
        estabelecimentos.executarComo("teste", () -> {
            mesa = mesaService.adicionar().getId();
            produto = produtos.save(new Produto("Pudim", Categoria.SOBREMESAS, new BigDecimal("14.00"), true)).getId();
            comanda = comandaService.abrir(mesa, "Ana");
            comandaService.adicionar(comanda, produto);
            item = comandaService.buscar(comanda).getItens().get(0).getId();
        });
    }

    private static MockHttpServletRequestBuilder post(String url, Object... variaveis) {
        return MockMvcRequestBuilders.post(url, variaveis).with(csrf());
    }

    @Test
    void semLoginTudoLevaATelaDeEntrada() throws Exception {
        for (String url : List.of("/", "/balcao", "/cardapio", "/configuracoes", "/mesas/" + mesa, "/comandas/" + comanda)) {
            mvc.perform(get(url)).andExpect(redirectedUrl("/entrar"));
        }
        mvc.perform(post("/mesas")).andExpect(redirectedUrl("/entrar"));
        mvc.perform(get("/entrar")).andExpect(status().isOk()).andExpect(content().string(not(containsString("abas"))));
        mvc.perform(get("/app.css")).andExpect(status().isOk());
    }

    @Test
    void entraComTesteESai() throws Exception {
        mvc.perform(post("/entrar").param("estabelecimento", "teste").param("senha", "errada"))
                .andExpect(redirectedUrl("/entrar?erro"));
        var sessao = (MockHttpSession) mvc.perform(
                        post("/entrar").param("estabelecimento", " Teste ").param("senha", "teste"))
                .andExpect(redirectedUrl("/")).andReturn().getRequest().getSession();
        mvc.perform(get("/").session(sessao)).andExpect(content().string(containsString("14,00")))
                .andExpect(content().string(containsString("Teste")));
        mvc.perform(post("/sair").session(sessao)).andExpect(redirectedUrl("/entrar?saiu"));
        assertThat(sessao.isInvalid()).isTrue();
    }

    @Test
    void formularioDeSessaoVencidaPedeLogin() throws Exception {
        mvc.perform(MockMvcRequestBuilders.post("/mesas")).andExpect(redirectedUrl("/entrar?expirou"));
        assertThat(quantasMesas("teste")).isEqualTo(1);
    }

    @Test
    void cadastraEstabelecimentoVazioQueJaPodeEntrar() throws Exception {
        String nome = "Cantina " + System.nanoTime();
        mvc.perform(post("/cadastro").param("nome", nome).param("senha", "senha-boa").param("confirmacao", "senha-boa"))
                .andExpect(redirectedUrl("/entrar"));
        mvc.perform(post("/entrar").param("estabelecimento", nome).param("senha", "senha-boa"))
                .andExpect(redirectedUrl("/"));
        assertThat(quantasMesas(nome)).isZero();
    }

    @Test
    void cadastroRecusaDadosInvalidos() throws Exception {
        mvc.perform(post("/cadastro").param("nome", "TESTE").param("senha", "senha-boa").param("confirmacao", "senha-boa"))
                .andExpect(content().string(containsString("Já existe um estabelecimento com esse nome.")));
        mvc.perform(post("/cadastro").param("nome", "").param("senha", "curta").param("confirmacao", "outra"))
                .andExpect(content().string(containsString("Informe o nome do estabelecimento.")))
                .andExpect(content().string(containsString("Use pelo menos 8 caracteres.")))
                .andExpect(content().string(containsString("As senhas não são iguais.")));
        String longa = "ã".repeat(40);
        mvc.perform(post("/cadastro").param("nome", "Longa").param("senha", longa).param("confirmacao", longa))
                .andExpect(content().string(containsString("Use uma senha mais curta.")));
    }

    @Test
    void umEstabelecimentoNaoVeNemAlteraOsDadosDoOutro() throws Exception {
        var ze = user(estabelecimentos.loadUserByUsername(OUTRO));
        mvc.perform(get("/").with(ze)).andExpect(content().string(containsString("Nenhuma mesa cadastrada")));
        mvc.perform(get("/cardapio").with(ze)).andExpect(content().string(not(containsString("Pudim"))));

        Long[] propria = new Long[1];
        estabelecimentos.executarComo(OUTRO, () -> propria[0] = comandaService.abrir(null, null));

        for (var pedido : List.of(
                get("/mesas/{id}", mesa),
                post("/mesas/{id}/remover", mesa),
                post("/comandas").param("mesaId", mesa.toString()),
                get("/cardapio/{id}", produto),
                post("/cardapio/{id}", produto).param("nome", "X").param("categoria", "OUTROS").param("preco", "1"),
                get("/comandas/{id}", comanda),
                get("/comandas/{id}/adicionar", comanda),
                get("/comandas/{id}/fechar", comanda),
                post("/comandas/{id}/itens", comanda).param("produtoId", produto.toString()),
                post("/comandas/{id}/itens", propria[0]).param("produtoId", produto.toString()),
                post("/comandas/{id}/itens/{i}/mais", comanda, item),
                post("/comandas/{id}/itens/{i}/menos", comanda, item),
                post("/comandas/{id}/fechar", comanda).param("formaPagamento", "PIX").param("subtotalConferido", "14.00"),
                post("/comandas/{id}/descartar", comanda))) {
            mvc.perform(pedido.with(ze)).andExpect(status().isNotFound());
        }

        estabelecimentos.executarComo("teste", () -> {
            assertThat(comandaService.buscar(comanda).isAberta()).isTrue();
            assertThat(comandaService.buscar(comanda).getQuantidadeItens()).isEqualTo(1);
            assertThat(produtos.findById(produto).orElseThrow().getNome()).isEqualTo("Pudim");
        });
    }

    @Test
    void cadaEstabelecimentoTemASuaMesaUm() {
        estabelecimentos.executarComo(OUTRO, () -> assertThat(mesaService.adicionar().getNumero()).isEqualTo(1));
        assertThat(quantasMesas("teste")).isEqualTo(1);
    }

    @Test
    void todasAsTelasMostramONomeEOBotaoSair() throws Exception {
        var ze = user(estabelecimentos.loadUserByUsername(OUTRO));
        for (String url : List.of("/", "/balcao", "/cardapio", "/configuracoes")) {
            mvc.perform(get(url).with(ze)).andExpect(content().string(containsString(OUTRO)))
                    .andExpect(content().string(containsString("Sair")));
        }
    }

    @Test
    void taxaDeServicoDesabilitadaSomeDoFechamentoSoDesteEstabelecimento() throws Exception {
        var teste = user(estabelecimentos.loadUserByUsername("teste"));
        mvc.perform(get("/comandas/{id}/fechar", comanda).with(teste))
                .andExpect(content().string(containsString("Taxa de serviço")));

        mvc.perform(post("/configuracoes").with(teste)).andExpect(redirectedUrl("/configuracoes"));
        mvc.perform(get("/configuracoes").with(teste)).andExpect(content().string(not(containsString("checked"))));
        mvc.perform(get("/comandas/{id}/fechar", comanda).with(teste))
                .andExpect(content().string(not(containsString("Taxa de serviço"))))
                .andExpect(content().string(not(containsString("15,40"))));
        estabelecimentos.executarComo(OUTRO,
                () -> assertThat(estabelecimentos.isTaxaServicoHabilitada()).isTrue());

        // Outro celular ainda estava com a tela antiga, com a taxa marcada.
        mvc.perform(post("/comandas/{id}/fechar", comanda).with(teste).param("formaPagamento", "PIX")
                        .param("cobrarServico", "true").param("subtotalConferido", "14.00"))
                .andExpect(redirectedUrl("/comandas/" + comanda + "/fechar"));
        mvc.perform(post("/comandas/{id}/fechar", comanda).with(teste).param("formaPagamento", "PIX")
                        .param("subtotalConferido", "14.00"))
                .andExpect(redirectedUrl("/comandas/" + comanda));
        estabelecimentos.executarComo("teste",
                () -> assertThat(comandaService.buscar(comanda).getTotal()).isEqualByComparingTo("14.00"));

        mvc.perform(post("/configuracoes").with(teste).param("taxaServicoHabilitada", "true"));
        mvc.perform(get("/configuracoes").with(teste)).andExpect(content().string(containsString("checked")));
    }

    private long quantasMesas(String nome) {
        long[] total = new long[1];
        estabelecimentos.executarComo(nome, () -> total[0] = mesas.count());
        return total[0];
    }
}
