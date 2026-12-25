package ma.lab2jee.tp15;

import jakarta.persistence.LockModeType;
import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface CompteRepository extends JpaRepository<Compte, Long> {

    List<Compte> findByAgenceIgnoreCaseOrderById(String agence);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select c from Compte c where c.id = :id")
    Optional<Compte> verrouiller(@Param("id") long id);

    @Query("select count(c) as nombre, sum(c.solde) as total from Compte c where c.devise = :devise")
    Totaux soldeParDevise(@Param("devise") Devise devise);

    interface Totaux {
        long getNombre();
        BigDecimal getTotal();
    }
}
