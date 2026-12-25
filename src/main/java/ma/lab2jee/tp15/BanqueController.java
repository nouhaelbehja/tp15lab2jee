package ma.lab2jee.tp15;

import java.util.List;
import java.util.Map;
import org.springframework.graphql.data.method.annotation.Argument;
import org.springframework.graphql.data.method.annotation.BatchMapping;
import org.springframework.graphql.data.method.annotation.MutationMapping;
import org.springframework.graphql.data.method.annotation.QueryMapping;
import org.springframework.stereotype.Controller;

@Controller
class BanqueController {

    private final BanqueService banque;

    BanqueController(BanqueService banque) {
        this.banque = banque;
    }

    @QueryMapping
    List<Compte> allComptes() {
        return banque.tous();
    }

    @QueryMapping
    Compte compteById(@Argument long id) {
        return banque.uneFiche(id);
    }

    @QueryMapping
    List<Compte> comptesParAgence(@Argument String agence) {
        return banque.parAgence(agence);
    }

    @QueryMapping
    BanqueService.SoldeStats totalSolde(@Argument Devise devise) {
        return banque.soldeStats(devise == null ? Devise.MAD : devise);
    }

    @MutationMapping
    Compte saveCompte(@Argument CompteRequest compte) {
        return banque.creer(compte);
    }

    @MutationMapping
    OperationCompte addTransaction(@Argument TransactionRequest transaction) {
        return banque.enregistrer(transaction);
    }

    @QueryMapping
    List<OperationCompte> compteTransactions(@Argument long id) {
        return banque.pourCompte(id);
    }

    @QueryMapping
    BanqueService.TransactionStats transactionStats(@Argument Devise devise) {
        return banque.operationStats(devise == null ? Devise.MAD : devise);
    }

    @BatchMapping(typeName = "Compte", field = "transactions")
    Map<Compte, List<OperationCompte>> transactions(List<Compte> comptes) {
        return banque.parCompte(comptes);
    }
}
