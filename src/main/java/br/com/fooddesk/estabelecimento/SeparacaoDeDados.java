package br.com.fooddesk.estabelecimento;

import org.hibernate.cfg.MultiTenancySettings;
import org.hibernate.context.spi.CurrentTenantIdentifierResolver;
import org.springframework.boot.hibernate.autoconfigure.HibernatePropertiesCustomizer;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;

import java.util.Map;

/**
 * Diz ao Hibernate qual estabelecimento está logado. Nas entidades com {@code @TenantId} ele grava esse valor
 * e filtra por ele em toda consulta JPQL e busca por id. Consultas nativas não são filtradas: evite-as.
 */
@Component
class SeparacaoDeDados implements CurrentTenantIdentifierResolver<Long>, HibernatePropertiesCustomizer {

    /** Sem login não há dados: nenhum estabelecimento tem este id. */
    private static final Long NENHUM = 0L;

    @Override
    public Long resolveCurrentTenantIdentifier() {
        Authentication autenticacao = SecurityContextHolder.getContext().getAuthentication();
        return autenticacao != null && autenticacao.getPrincipal() instanceof EstabelecimentoLogado logado
                ? logado.getId() : NENHUM;
    }

    @Override
    public boolean validateExistingCurrentSessions() {
        return true;
    }

    @Override
    public void customize(Map<String, Object> propriedades) {
        propriedades.put(MultiTenancySettings.MULTI_TENANT_IDENTIFIER_RESOLVER, this);
    }
}
