package ma.lab2jee.tp15;

import java.math.BigDecimal;
import java.util.Collection;
import java.util.List;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface OperationRepository extends JpaRepository<OperationCompte, Long> {

    @EntityGraph(attributePaths = "compte")
    List<OperationCompte> findByCompteIdInOrderByDateDescIdDesc(Collection<Long> ids);

    @Query("""
            select o.type as type, count(o) as nombre, sum(o.montant) as total
            from OperationCompte o where o.compte.devise = :devise group by o.type
            """)
    List<Totaux> sommesParType(@Param("devise") Devise devise);

    interface Totaux {
        TypeTransaction getType();
        long getNombre();
        BigDecimal getTotal();
    }
}
