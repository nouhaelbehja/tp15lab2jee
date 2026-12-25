package ma.lab2jee.tp15;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import java.math.BigDecimal;
import java.time.LocalDate;

@Entity
public class Compte {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, precision = 14, scale = 2)
    private BigDecimal solde;

    @Column(nullable = false)
    private LocalDate dateCreation;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 10)
    private TypeCompte type;

    @Column(nullable = false, length = 100)
    private String titulaire;

    @Column(nullable = false, length = 80)
    private String agence;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 3)
    private Devise devise;

    @Column(nullable = false)
    private boolean actif;

    protected Compte() {
    }

    Compte(BigDecimal solde, LocalDate dateCreation, TypeCompte type,
           String titulaire, String agence, Devise devise, boolean actif) {
        this.solde = solde;
        this.dateCreation = dateCreation;
        this.type = type;
        this.titulaire = titulaire;
        this.agence = agence;
        this.devise = devise;
        this.actif = actif;
    }

    void appliquer(BigDecimal mouvement) {
        solde = solde.add(mouvement);
    }

    public Long getId() { return id; }
    public BigDecimal getSolde() { return solde; }
    public LocalDate getDateCreation() { return dateCreation; }
    public TypeCompte getType() { return type; }
    public String getTitulaire() { return titulaire; }
    public String getAgence() { return agence; }
    public Devise getDevise() { return devise; }
    public boolean isActif() { return actif; }
}
