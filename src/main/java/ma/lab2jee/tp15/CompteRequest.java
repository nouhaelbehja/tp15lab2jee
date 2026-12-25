package ma.lab2jee.tp15;

import java.math.BigDecimal;

public record CompteRequest(BigDecimal solde, String dateCreation, TypeCompte type,
                            String titulaire, String agence, Devise devise, boolean actif) {
}
