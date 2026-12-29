package br.com.fooddesk.cardapio;

import br.com.fooddesk.comum.NaoEncontradoException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.text.Collator;
import java.util.Comparator;
import java.util.EnumMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.stream.Collectors;

@Service
@Transactional(readOnly = true)
public class CardapioService {

    private final ProdutoRepository produtos;

    CardapioService(ProdutoRepository produtos) {
        this.produtos = produtos;
    }

    public Map<Categoria, List<Produto>> completo() {
        return porCategoria(produtos.findAll());
    }

    public Map<Categoria, List<Produto>> disponivel() {
        return porCategoria(produtos.findByDisponivelTrue());
    }

    public Produto buscar(Long id) {
        return produtos.findById(id)
                .orElseThrow(() -> new NaoEncontradoException("Produto não encontrado."));
    }

    @Transactional
    public void criar(ProdutoForm form) {
        produtos.save(new Produto(form.getNome().trim(), form.getCategoria(), form.precoDecimal(), form.isDisponivel()));
    }

    @Transactional
    public void alterar(Long id, ProdutoForm form) {
        buscar(id).atualizar(form.getNome().trim(), form.getCategoria(), form.precoDecimal(), form.isDisponivel());
    }

    /** Ordena aqui, e não no banco, para que "Água" venha antes de "Refrigerante". */
    private static Map<Categoria, List<Produto>> porCategoria(List<Produto> lista) {
        Collator alfabetica = Collator.getInstance(Locale.forLanguageTag("pt-BR"));
        return lista.stream().sorted(Comparator.comparing(Produto::getNome, alfabetica)).collect(Collectors.groupingBy(
                Produto::getCategoria, () -> new EnumMap<>(Categoria.class), Collectors.toList()));
    }
}
