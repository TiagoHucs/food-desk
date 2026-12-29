package br.com.fooddesk.estabelecimento;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

interface EstabelecimentoRepository extends JpaRepository<Estabelecimento, Long> {

    Optional<Estabelecimento> findByLogin(String login);

    boolean existsByLogin(String login);
}
