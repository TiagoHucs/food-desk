package br.com.fooddesk.comanda;

import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;

import java.util.List;
import java.util.Optional;

public interface ComandaRepository extends JpaRepository<Comanda, Long> {

    @Query("""
            select distinct c from Comanda c left join fetch c.mesa left join fetch c.itens
            where c.status = br.com.fooddesk.comanda.StatusComanda.ABERTA order by c.id""")
    List<Comanda> abertas();

    @Query("select c from Comanda c left join fetch c.mesa left join fetch c.itens where c.id = :id")
    Optional<Comanda> comItens(Long id);

    /** Trava a comanda, para que dois celulares não alterem a mesma conta ao mesmo tempo. */
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select c from Comanda c where c.id = :id")
    Optional<Comanda> travar(Long id);

    boolean existsByMesaIdAndStatus(Long mesaId, StatusComanda status);
}
