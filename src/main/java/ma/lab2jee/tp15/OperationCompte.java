package ma.lab2jee.tp15;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import java.math.BigDecimal;
import java.time.LocalDate;

@Entity
@Table(name = "operation_compte")
public class OperationCompte {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, precision = 14, scale = 2)
    private BigDecimal montant;

    @Column(nullable = false)
    private LocalDate date;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 10)
    private TypeTransaction type;

    @Column(nullable = false, length = 120)
    private String libelle;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "compte_id", nullable = false)
    private Compte compte;

    protected OperationCompte() {
    }

    OperationCompte(BigDecimal montant, LocalDate date, TypeTransaction type, String libelle, Compte compte) {
        this.montant = montant;
        this.date = date;
        this.type = type;
        this.libelle = libelle;
        this.compte = compte;
    }

    public Long getId() { return id; }
    public BigDecimal getMontant() { return montant; }
    public LocalDate getDate() { return date; }
    public TypeTransaction getType() { return type; }
    public String getLibelle() { return libelle; }
    public Compte getCompte() { return compte; }
}
