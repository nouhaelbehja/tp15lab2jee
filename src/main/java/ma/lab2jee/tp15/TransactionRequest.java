package ma.lab2jee.tp15;

import java.math.BigDecimal;

public record TransactionRequest(Long compteId, BigDecimal montant, String date,
                                 TypeTransaction type, String libelle) {
}
