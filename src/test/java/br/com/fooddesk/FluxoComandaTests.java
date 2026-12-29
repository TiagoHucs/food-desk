package br.com.fooddesk;

import br.com.fooddesk.cardapio.Categoria;
import br.com.fooddesk.cardapio.Produto;
import br.com.fooddesk.cardapio.ProdutoRepository;
import br.com.fooddesk.comanda.Comanda;
import br.com.fooddesk.comanda.ComandaRepository;
import br.com.fooddesk.comanda.ComandaService;
import br.com.fooddesk.comanda.FormaPagamento;
import br.com.fooddesk.comum.RegraException;
import br.com.fooddesk.mesa.Mesa;
import br.com.fooddesk.mesa.MesaRepository;
import br.com.fooddesk.mesa.MesaService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.security.concurrent.DelegatingSecurityContextCallable;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.test.context.TestSecurityContextHolder;
import org.springframework.security.test.context.support.WithUserDetails;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.RequestBuilder;
import org.springframework.test.web.servlet.ResultActions;
import org.springframework.test.web.servlet.request.MockHttpServletRequestBuilder;
import org.springframework.test.web.servlet.request.MockMvcRequestBuilders;

import java.math.BigDecimal;
import java.util.concurrent.Callable;
import java.util.concurrent.Executors;
import java.util.stream.IntStream;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.not;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.flash;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.redirectedUrl;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
@WithUserDetails("teste")
class FluxoComandaTests {

    @Autowired MockMvc mvc;
    @Autowired ProdutoRepository produtos;
    @Autowired MesaRepository mesas;
    @Autowired ComandaRepository comandas;
    @Autowired ComandaService comandaService;
    @Autowired MesaService mesaService;

    Mesa mesa;
    Produto chopp;

    @BeforeEach
    void preparar() {
        comandas.deleteAll();
        mesas.deleteAll();
        produtos.deleteAll();
        mesa = mesaService.adicionar();
        chopp = produtos.save(new Produto("Chopp", Categoria.CERVEJAS, new BigDecimal("9.95"), true));
    }

    /** A requisição limpa o login da thread ao terminar; devolve, para o teste seguir chamando os serviços. */
    private ResultActions executar(RequestBuilder requisicao) throws Exception {
        ResultActions resultado = mvc.perform(requisicao);
        SecurityContextHolder.setContext(TestSecurityContextHolder.getContext());
        return resultado;
    }

    private static MockHttpServletRequestBuilder post(String url, Object... variaveis) {
        return MockMvcRequestBuilders.post(url, variaveis).with(csrf());
    }

    @Test
    void atendeDaAberturaAoPagamento() throws Exception {
        executar(post("/comandas").param("mesaId", mesa.getId().toString()).param("cliente", " Ana "))
                .andExpect(status().is3xxRedirection());
        Long id = comandas.abertas().get(0).getId();

        for (int i = 0; i < 3; i++) {
            executar(post("/comandas/{id}/itens", id).param("produtoId", chopp.getId().toString()))
                    .andExpect(redirectedUrl("/comandas/" + id + "/adicionar"));
        }
        executar(get("/")).andExpect(content().string(containsString("29,85")));
        executar(get("/comandas/{id}/adicionar", id)).andExpect(content().string(containsString("3×")));
        executar(get("/comandas/{id}/fechar", id)).andExpect(content().string(containsString("32,84")));

        executar(post("/comandas/{id}/fechar", id).param("formaPagamento", "PIX")
                        .param("cobrarServico", "true").param("subtotalConferido", "29.85"))
                .andExpect(redirectedUrl("/comandas/" + id));

        Comanda fechada = comandaService.buscar(id);
        assertThat(fechada.isAberta()).isFalse();
        assertThat(fechada.getTaxaServico()).isEqualByComparingTo("2.99");
        assertThat(fechada.getTotal()).isEqualByComparingTo("32.84");
        executar(get("/comandas/{id}", id)).andExpect(content().string(containsString("Pix")));
        executar(get("/")).andExpect(content().string(containsString("Livre")));
        assertThatThrownBy(() -> comandaService.adicionar(id, chopp.getId())).isInstanceOf(RegraException.class);
    }

    @Test
    void mudarPrecoNaoAlteraItemJaLancado() {
        Long id = comandaService.abrir(null, null);
        comandaService.adicionar(id, chopp.getId());
        chopp.atualizar("Chopp", Categoria.CERVEJAS, new BigDecimal("12.00"), true);
        produtos.save(chopp);
        comandaService.adicionar(id, chopp.getId());

        Comanda comanda = comandaService.buscar(id);
        assertThat(comanda.getItens()).hasSize(2);
        assertThat(comanda.getSubtotal()).isEqualByComparingTo("21.95");
    }

    @Test
    void naoFechaSeOTotalMudouDepoisDeConferido() throws Exception {
        Long id = comandaService.abrir(mesa.getId(), null);
        comandaService.adicionar(id, chopp.getId());
        comandaService.adicionar(id, chopp.getId());

        executar(post("/comandas/{id}/fechar", id).param("formaPagamento", "PIX").param("subtotalConferido", "9.95"))
                .andExpect(redirectedUrl("/comandas/" + id + "/fechar"))
                .andExpect(flash().attributeExists("erro"));
        assertThat(comandaService.buscar(id).isAberta()).isTrue();
    }

    @Test
    void lancamentosSimultaneosNaoSePerdem() throws Exception {
        Long id = comandaService.abrir(mesa.getId(), null);
        var executor = Executors.newFixedThreadPool(5);
        try {
            Callable<Void> lancar = () -> {
                comandaService.adicionar(id, chopp.getId());
                return null;
            };
            for (var resultado : executor.invokeAll(IntStream.range(0, 20).mapToObj(i -> new DelegatingSecurityContextCallable<>(lancar)).toList())) {
                resultado.get();
            }
        } finally {
            executor.shutdown();
        }
        assertThat(comandaService.buscar(id).getQuantidadeItens()).isEqualTo(20);
    }

    @Test
    void retirarOUltimoRemoveOItemEPermiteDescartar() throws Exception {
        Long id = comandaService.abrir(mesa.getId(), null);
        comandaService.adicionar(id, chopp.getId());
        assertThatThrownBy(() -> comandaService.descartar(id)).isInstanceOf(RegraException.class);
        Long item = comandaService.buscar(id).getItens().get(0).getId();
        comandaService.retirarItem(id, item);
        assertThatThrownBy(() -> comandaService.fechar(id, FormaPagamento.PIX, false, BigDecimal.ZERO))
                .isInstanceOf(RegraException.class);

        executar(post("/comandas/{id}/descartar", id)).andExpect(redirectedUrl("/mesas/" + mesa.getId()));
        executar(get("/comandas/{id}", id)).andExpect(status().isNotFound());
    }

    @Test
    void mesaComComandaAbertaNaoPodeSerRemovida() {
        comandaService.abrir(mesa.getId(), null);
        assertThatThrownBy(() -> mesaService.remover(mesa.getId())).isInstanceOf(RegraException.class);
    }

    @Test
    void mesaRemovidaVoltaComOMesmoNumero() {
        Mesa segunda = mesaService.adicionar();
        assertThat(segunda.getNumero()).isEqualTo(2);
        mesaService.remover(mesa.getId());
        assertThat(mesaService.adicionar().getNumero()).isEqualTo(1);
        assertThat(mesaService.adicionar().getNumero()).isEqualTo(3);
    }

    @Test
    void cadastroAceitaVirgulaOuPontoERecusaPrecoInvalido() throws Exception {
        executar(post("/cardapio/novo").param("nome", "Suco").param("categoria", "SEM_ALCOOL").param("preco", "12,5"))
                .andExpect(redirectedUrl("/cardapio"));
        executar(post("/cardapio/novo").param("nome", "Torta").param("categoria", "SOBREMESAS").param("preco", "12.50"))
                .andExpect(redirectedUrl("/cardapio"));
        assertThat(produtos.findAll()).filteredOn(p -> !p.getNome().equals("Chopp"))
                .allSatisfy(p -> assertThat(p.getPreco()).isEqualByComparingTo("12.50"));

        executar(post("/cardapio/novo").param("nome", "").param("categoria", "").param("preco", "abc"))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("Informe o preço no formato 12,50.")))
                .andExpect(content().string(containsString("Escolha uma categoria.")));
    }

    @Test
    void produtoIndisponivelSaiDosPedidos() throws Exception {
        Long id = comandaService.abrir(null, null);
        executar(post("/cardapio/{id}", chopp.getId()).param("nome", "Chopp").param("categoria", "CERVEJAS")
                .param("preco", "9,95").param("_disponivel", "on")).andExpect(redirectedUrl("/cardapio"));

        executar(get("/comandas/{id}/adicionar", id)).andExpect(content().string(not(containsString("Chopp"))));
        executar(get("/cardapio")).andExpect(content().string(containsString("Indisponível")));
        assertThatThrownBy(() -> comandaService.adicionar(id, chopp.getId())).isInstanceOf(RegraException.class);
    }
}
