package ma.lab2jee.tp15;

import java.math.BigDecimal;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;

@SpringBootApplication
public class BanqueGraphqlApplication {

    public static void main(String[] args) {
        SpringApplication.run(BanqueGraphqlApplication.class, args);
    }

    @Bean
    CommandLineRunner comptesDeDemonstration(BanqueService banque) {
        return args -> {
            Compte amal = banque.creer(new CompteRequest(new BigDecimal("2950.00"), "2025-01-14",
                    TypeCompte.COURANT, "Amal Idrissi", "Casablanca Centre", Devise.MAD, true));
            Compte yassine = banque.creer(new CompteRequest(new BigDecimal("7200.00"), "2025-02-03",
                    TypeCompte.EPARGNE, "Yassine El Amrani", "Rabat Agdal", Devise.MAD, true));
            banque.creer(new CompteRequest(new BigDecimal("1250.50"), "2025-03-21",
                    TypeCompte.COURANT, "Nora Bennis", "Tanger Marina", Devise.EUR, true));
            banque.creer(new CompteRequest(new BigDecimal("890.00"), "2025-04-11",
                    TypeCompte.EPARGNE, "Sami Alaoui", "Fès Médina", Devise.USD, false));
            banque.enregistrer(new TransactionRequest(amal.getId(), new BigDecimal("500.00"),
                    "2025-04-15", TypeTransaction.DEPOT, "Dépôt au guichet"));
            banque.enregistrer(new TransactionRequest(amal.getId(), new BigDecimal("200.00"),
                    "2025-04-19", TypeTransaction.RETRAIT, "Retrait en agence"));
            banque.enregistrer(new TransactionRequest(yassine.getId(), new BigDecimal("1250.00"),
                    "2025-04-21", TypeTransaction.DEPOT, "Versement épargne"));
        };
    }
}
