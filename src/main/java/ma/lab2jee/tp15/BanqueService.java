package ma.lab2jee.tp15;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.time.format.ResolverStyle;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional(readOnly = true)
public class BanqueService {

    private static final BigDecimal CENTIME = new BigDecimal("0.01");
    private static final BigDecimal SOLDE_MAX = new BigDecimal("999999999999.99");
    private static final DateTimeFormatter DATE_AVEC_BARRES =
            DateTimeFormatter.ofPattern("uuuu/MM/dd").withResolverStyle(ResolverStyle.STRICT);

    private final CompteRepository comptes;
    private final OperationRepository operations;

    BanqueService(CompteRepository comptes, OperationRepository operations) {
        this.comptes = comptes;
        this.operations = operations;
    }

    List<Compte> tous() {
        return comptes.findAll(Sort.by("id"));
    }

    Compte uneFiche(long id) {
        return comptes.findById(id).orElseThrow(() -> BanqueException.introuvable(id));
    }

    List<Compte> parAgence(String agence) {
        return comptes.findByAgenceIgnoreCaseOrderById(texte(agence, "L’agence", 80));
    }

    @Transactional
    public Compte creer(CompteRequest demande) {
        return comptes.save(new Compte(montant(demande.solde(), "Le solde", BigDecimal.ZERO),
                date(demande.dateCreation()), demande.type(), texte(demande.titulaire(), "Le titulaire", 100),
                texte(demande.agence(), "L’agence", 80), demande.devise(), demande.actif()));
    }

    @Transactional
    public OperationCompte enregistrer(TransactionRequest demande) {
        Compte compte = comptes.verrouiller(demande.compteId())
                .orElseThrow(() -> BanqueException.introuvable(demande.compteId()));
        if (!compte.isActif()) {
            throw BanqueException.invalide("COMPTE_INACTIF", "Ce compte est inactif.");
        }

        BigDecimal montant = montant(demande.montant(), "Le montant", CENTIME);
        BigDecimal mouvement = demande.type() == TypeTransaction.RETRAIT ? montant.negate() : montant;
        BigDecimal prochainSolde = compte.getSolde().add(mouvement);
        if (prochainSolde.signum() < 0) {
            throw BanqueException.invalide("SOLDE_INSUFFISANT", "Solde insuffisant pour effectuer le retrait.");
        }
        if (prochainSolde.compareTo(SOLDE_MAX) > 0) {
            throw BanqueException.invalide("SOLDE_MAXIMAL", "Le solde maximal serait dépassé.");
        }

        LocalDate dateOperation = date(demande.date());
        if (dateOperation.isBefore(compte.getDateCreation())) {
            throw BanqueException.invalide("DATE_INVALIDE", "L’opération précède la création du compte.");
        }

        String libelle = texte(demande.libelle(), "Le libellé", 120);
        compte.appliquer(mouvement);
        return operations.save(new OperationCompte(montant, dateOperation, demande.type(), libelle, compte));
    }

    List<OperationCompte> pourCompte(long id) {
        uneFiche(id);
        return operations.findByCompteIdInOrderByDateDescIdDesc(List.of(id));
    }

    Map<Compte, List<OperationCompte>> parCompte(List<Compte> groupes) {
        Map<Long, List<OperationCompte>> parId = new LinkedHashMap<>();
        if (!groupes.isEmpty()) {
            List<Long> ids = groupes.stream().map(Compte::getId).toList();
            operations.findByCompteIdInOrderByDateDescIdDesc(ids).forEach(operation ->
                    parId.computeIfAbsent(operation.getCompte().getId(), id -> new ArrayList<>()).add(operation));
        }
        Map<Compte, List<OperationCompte>> resultat = new LinkedHashMap<>();
        groupes.forEach(compte -> resultat.put(compte, parId.getOrDefault(compte.getId(), List.of())));
        return resultat;
    }

    SoldeStats soldeStats(Devise devise) {
        CompteRepository.Totaux totaux = comptes.soldeParDevise(devise);
        BigDecimal somme = totaux.getTotal() == null ? BigDecimal.ZERO : totaux.getTotal();
        BigDecimal moyenne = totaux.getNombre() == 0 ? BigDecimal.ZERO
                : somme.divide(BigDecimal.valueOf(totaux.getNombre()), 2, RoundingMode.HALF_UP);
        return new SoldeStats(devise, totaux.getNombre(), somme, moyenne);
    }

    TransactionStats operationStats(Devise devise) {
        long nombre = 0;
        BigDecimal depots = BigDecimal.ZERO;
        BigDecimal retraits = BigDecimal.ZERO;
        for (OperationRepository.Totaux totaux : operations.sommesParType(devise)) {
            nombre += totaux.getNombre();
            if (totaux.getType() == TypeTransaction.DEPOT) {
                depots = totaux.getTotal();
            } else {
                retraits = totaux.getTotal();
            }
        }
        return new TransactionStats(devise, nombre, depots, retraits);
    }

    private static String texte(String valeur, String nom, int taille) {
        String nettoye = valeur.strip();
        if (nettoye.isEmpty() || nettoye.length() > taille) {
            throw BanqueException.invalide("CHAMP_INVALIDE", nom + " doit contenir de 1 à " + taille + " caractères.");
        }
        return nettoye;
    }

    private static BigDecimal montant(BigDecimal valeur, String nom, BigDecimal minimum) {
        if (valeur.compareTo(minimum) < 0 || valeur.compareTo(SOLDE_MAX) > 0
                || valeur.stripTrailingZeros().scale() > 2) {
            throw BanqueException.invalide("MONTANT_INVALIDE", nom + " est hors limites ou comporte plus de deux décimales.");
        }
        return valeur.setScale(2);
    }

    private static LocalDate date(String valeur) {
        LocalDate resultat;
        try {
            resultat = valeur.contains("/") ? LocalDate.parse(valeur, DATE_AVEC_BARRES) : LocalDate.parse(valeur);
        } catch (DateTimeParseException erreur) {
            throw BanqueException.invalide("DATE_INVALIDE", "Utilise une date valide au format AAAA-MM-JJ.");
        }
        if (resultat.isAfter(LocalDate.now())) {
            throw BanqueException.invalide("DATE_INVALIDE", "Une date future est interdite.");
        }
        return resultat;
    }

    record SoldeStats(Devise devise, long count, BigDecimal sum, BigDecimal average) {
    }

    record TransactionStats(Devise devise, long count, BigDecimal sumDepots, BigDecimal sumRetraits) {
    }
}
