package br.com.fooddesk.estabelecimento;

import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContext;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class EstabelecimentoService implements UserDetailsService {

    private final EstabelecimentoRepository estabelecimentos;
    private final PasswordEncoder codificador;
    private final SeparacaoDeDados separacao;

    EstabelecimentoService(EstabelecimentoRepository estabelecimentos, PasswordEncoder codificador,
                           SeparacaoDeDados separacao) {
        this.estabelecimentos = estabelecimentos;
        this.codificador = codificador;
        this.separacao = separacao;
    }

    @Override
    public EstabelecimentoLogado loadUserByUsername(String nome) {
        return estabelecimentos.findByLogin(Estabelecimento.login(nome)).map(EstabelecimentoLogado::new)
                .orElseThrow(() -> new UsernameNotFoundException("Estabelecimento não encontrado."));
    }

    /** Devolve falso se já existe um estabelecimento com esse nome. */
    public boolean cadastrar(String nome, String senha) {
        if (estabelecimentos.existsByLogin(Estabelecimento.login(nome))) {
            return false;
        }
        try {
            estabelecimentos.save(new Estabelecimento(nome, codificador.encode(senha)));
            return true;
        } catch (DataIntegrityViolationException e) {
            return false; // outro celular cadastrou o mesmo nome neste instante
        }
    }

    /** Lida sempre do banco: a mudança feita em um celular vale na hora para os outros. */
    @Transactional(readOnly = true)
    public boolean isTaxaServicoHabilitada() {
        return logado().isTaxaServicoHabilitada();
    }

    @Transactional
    public void habilitarTaxaServico(boolean habilitada) {
        logado().setTaxaServicoHabilitada(habilitada);
    }

    private Estabelecimento logado() {
        return estabelecimentos.findById(separacao.resolveCurrentTenantIdentifier()).orElseThrow();
    }

    /** Executa fora de uma requisição (na inicialização, por exemplo) com os dados de um estabelecimento. */
    public void executarComo(String nome, Runnable acao) {
        EstabelecimentoLogado logado = loadUserByUsername(nome);
        SecurityContext anterior = SecurityContextHolder.getContext();
        SecurityContext contexto = SecurityContextHolder.createEmptyContext();
        contexto.setAuthentication(
                UsernamePasswordAuthenticationToken.authenticated(logado, null, logado.getAuthorities()));
        SecurityContextHolder.setContext(contexto);
        try {
            acao.run();
        } finally {
            SecurityContextHolder.setContext(anterior);
        }
    }
}
