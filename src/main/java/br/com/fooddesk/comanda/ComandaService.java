package br.com.fooddesk.comanda;

import br.com.fooddesk.cardapio.CardapioService;
import br.com.fooddesk.cardapio.Produto;
import br.com.fooddesk.comum.NaoEncontradoException;
import br.com.fooddesk.comum.RegraException;
import br.com.fooddesk.estabelecimento.EstabelecimentoService;
import br.com.fooddesk.mesa.Mesa;
import br.com.fooddesk.mesa.MesaRepository;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.List;

@Service
@Transactional(readOnly = true)
public class ComandaService {

    private static final int TAMANHO_CLIENTE = 60;

    private final ComandaRepository comandas;
    private final MesaRepository mesas;
    private final CardapioService cardapio;
    private final EstabelecimentoService estabelecimentos;
    private final BigDecimal percentualServico;

    ComandaService(ComandaRepository comandas, MesaRepository mesas, CardapioService cardapio,
                   EstabelecimentoService estabelecimentos,
                   @Value("${fooddesk.taxa-servico}") BigDecimal percentualServico) {
        this.comandas = comandas;
        this.mesas = mesas;
        this.cardapio = cardapio;
        this.estabelecimentos = estabelecimentos;
        this.percentualServico = percentualServico;
    }

    public List<Comanda> abertasNaMesa(Long mesaId) {
        return comandas.abertas().stream()
                .filter(c -> c.getMesa() != null && c.getMesa().getId().equals(mesaId)).toList();
    }

    public List<Comanda> abertasNoBalcao() {
        return comandas.abertas().stream().filter(c -> c.getMesa() == null).toList();
    }

    public Comanda buscar(Long id) {
        return comandas.comItens(id).orElseThrow(ComandaService::naoEncontrada);
    }

    public BigDecimal calcularServico(Comanda comanda) {
        return comanda.getSubtotal().multiply(percentualServico).divide(BigDecimal.valueOf(100), 2, RoundingMode.HALF_UP);
    }

    public boolean isServicoHabilitado() {
        return estabelecimentos.isTaxaServicoHabilitada();
    }

    public BigDecimal getPercentualServico() {
        return percentualServico;
    }

    /** {@code mesaId} nulo abre uma comanda de balcão. */
    @Transactional
    public Long abrir(Long mesaId, String cliente) {
        Mesa mesa = mesaId == null ? null : mesas.travar(mesaId).filter(Mesa::isAtiva)
                .orElseThrow(() -> new NaoEncontradoException("Mesa não encontrada."));
        String nome = cliente == null || cliente.isBlank() ? null : cliente.trim();
        if (nome != null && nome.length() > TAMANHO_CLIENTE) {
            throw new RegraException("O nome do cliente pode ter no máximo 60 caracteres.",
                    mesa == null ? "/balcao" : "/mesas/" + mesaId);
        }
        return comandas.save(new Comanda(mesa, nome)).getId();
    }

    @Transactional
    public void adicionar(Long id, Long produtoId) {
        Comanda comanda = travarAberta(id);
        Produto produto = cardapio.buscar(produtoId);
        if (!produto.isDisponivel()) {
            throw new RegraException(produto.getNome() + " não está mais disponível.", "/comandas/" + id + "/adicionar");
        }
        comanda.adicionar(produto);
    }

    @Transactional
    public void repetirItem(Long id, Long itemId) {
        exigirItem(travarAberta(id).repetirUm(itemId), id);
    }

    @Transactional
    public void retirarItem(Long id, Long itemId) {
        exigirItem(travarAberta(id).retirarUm(itemId), id);
    }

    /** O subtotal conferido na tela precisa bater com o atual: outro celular pode ter lançado itens. */
    @Transactional
    public void fechar(Long id, FormaPagamento formaPagamento, boolean cobrarServico, BigDecimal subtotalConferido) {
        Comanda comanda = travarAberta(id);
        if (comanda.getItens().isEmpty()) {
            throw new RegraException("A comanda está vazia.", "/comandas/" + id);
        }
        if (comanda.getSubtotal().compareTo(subtotalConferido) != 0) {
            throw new RegraException("A comanda mudou enquanto você fechava. Confira o novo total.",
                    "/comandas/" + id + "/fechar");
        }
        if (cobrarServico && !isServicoHabilitado()) {
            throw new RegraException("A taxa de serviço foi desabilitada enquanto você fechava. Confira o novo total.",
                    "/comandas/" + id + "/fechar");
        }
        comanda.fechar(formaPagamento, cobrarServico ? calcularServico(comanda) : BigDecimal.ZERO.setScale(2));
    }

    /** Só apaga comanda vazia, aberta por engano. Devolve a tela da mesa ou do balcão. */
    @Transactional
    public String descartar(Long id) {
        Comanda comanda = travarAberta(id);
        if (!comanda.getItens().isEmpty()) {
            throw new RegraException("Retire os itens antes de descartar a comanda.", "/comandas/" + id);
        }
        String caminho = comanda.getCaminhoLocal();
        comandas.delete(comanda);
        return caminho;
    }

    private Comanda travarAberta(Long id) {
        Comanda comanda = comandas.travar(id).orElseThrow(ComandaService::naoEncontrada);
        if (!comanda.isAberta()) {
            throw new RegraException("Esta comanda já foi fechada.", "/comandas/" + id);
        }
        return comanda;
    }

    private static void exigirItem(boolean encontrado, Long id) {
        if (!encontrado) {
            throw new RegraException("Esse item já foi retirado da comanda.", "/comandas/" + id);
        }
    }

    private static NaoEncontradoException naoEncontrada() {
        return new NaoEncontradoException("Comanda não encontrada.");
    }
}
