package br.com.fooddesk.mesa;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import org.hibernate.annotations.TenantId;

/** Mesas removidas ficam inativas, para que as comandas antigas continuem apontando para elas. */
@Entity
public class Mesa {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @TenantId
    private Long estabelecimentoId;

    private int numero;

    private boolean ativa = true;

    protected Mesa() {
    }

    public Mesa(int numero) {
        this.numero = numero;
    }

    public Long getId() {
        return id;
    }

    public int getNumero() {
        return numero;
    }

    public boolean isAtiva() {
        return ativa;
    }

    void setAtiva(boolean ativa) {
        this.ativa = ativa;
    }
}
