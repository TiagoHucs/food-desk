package br.com.fooddesk.mesa;

import br.com.fooddesk.comanda.Comanda;
import br.com.fooddesk.comanda.ComandaRepository;
import br.com.fooddesk.comanda.StatusComanda;
import br.com.fooddesk.comum.NaoEncontradoException;
import br.com.fooddesk.comum.RegraException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
@Transactional(readOnly = true)
public class MesaService {

    private final MesaRepository mesas;
    private final ComandaRepository comandas;

    MesaService(MesaRepository mesas, ComandaRepository comandas) {
        this.mesas = mesas;
        this.comandas = comandas;
    }

    public List<MesaResumo> salao() {
        Map<Long, List<Comanda>> porMesa = comandas.abertas().stream()
                .filter(c -> c.getMesa() != null)
                .collect(Collectors.groupingBy(c -> c.getMesa().getId()));
        return mesas.findAllByOrderByNumero().stream()
                .filter(Mesa::isAtiva)
                .map(m -> resumir(m, porMesa.getOrDefault(m.getId(), List.of())))
                .toList();
    }

    public Mesa buscar(Long id) {
        return mesas.findById(id).filter(Mesa::isAtiva)
                .orElseThrow(() -> new NaoEncontradoException("Mesa não encontrada."));
    }

    /** Usa o menor número livre, reativando a mesa se ela já existiu com esse número. */
    @Transactional
    public Mesa adicionar() {
        int proximo = 1;
        for (Mesa mesa : mesas.findAllByOrderByNumero()) {
            if (!mesa.isAtiva()) {
                mesa.setAtiva(true);
                return mesa;
            }
            if (mesa.getNumero() > proximo) {
                break;
            }
            proximo = mesa.getNumero() + 1;
        }
        return mesas.save(new Mesa(proximo));
    }

    @Transactional
    public void remover(Long id) {
        Mesa mesa = mesas.travar(id).filter(Mesa::isAtiva)
                .orElseThrow(() -> new NaoEncontradoException("Mesa não encontrada."));
        if (comandas.existsByMesaIdAndStatus(id, StatusComanda.ABERTA)) {
            throw new RegraException("Feche as comandas antes de remover a mesa.", "/mesas/" + id);
        }
        mesa.setAtiva(false);
    }

    private static MesaResumo resumir(Mesa mesa, List<Comanda> abertas) {
        BigDecimal total = abertas.stream().map(Comanda::getSubtotal).reduce(BigDecimal.ZERO, BigDecimal::add);
        LocalDateTime desde = abertas.stream().map(Comanda::getAbertaEm).min(Comparator.naturalOrder()).orElse(null);
        return new MesaResumo(mesa.getId(), mesa.getNumero(), abertas.size(), total, desde);
    }
}
