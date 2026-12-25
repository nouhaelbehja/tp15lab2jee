# TP 15 — Comptes et transactions GraphQL

Service Spring Boot, Spring GraphQL, JPA et H2. L’API permet de sélectionner les champs retournés, de créer des comptes, de consulter leur historique et d’effectuer des dépôts et des retraits.

## Personnalisation

| Ressource | Champs ajoutés |
| --- | --- |
| Compte | `titulaire`, `agence`, `devise` et `actif` |
| Transaction | `libelle` pour décrire le mouvement |

La recherche par agence ignore la casse. Les statistiques sont calculées devise par devise, avec MAD par défaut. La liste de transactions est accessible depuis un compte ou par une requête dédiée. Quatre comptes fictifs et trois opérations sont chargés au démarrage.

## Démarrage

Prérequis — JDK 17 et Maven 3.9 ou supérieur.

```powershell
mvn spring-boot:run
```

| Ressource | Adresse |
| --- | --- |
| GraphiQL | http://127.0.0.1:8085/graphiql |
| API | http://127.0.0.1:8085/graphql |
| Console H2 | http://127.0.0.1:8085/h2-console |

GraphiQL charge ses ressources d’interface via le réseau. Le fichier [requetes.http](requetes.http) et l’envoi de JSON à `/graphql` permettent aussi de tester l’API. Pour la console H2, utiliser `jdbc:h2:mem:banque_tp15`, l’utilisateur `sa` et un mot de passe vide.

## Opérations

| Type | Opération |
| --- | --- |
| Query | `allComptes`, `compteById`, `comptesParAgence` |
| Query | `compteTransactions`, `totalSolde`, `transactionStats` |
| Mutation | `saveCompte` et `addTransaction` |

```graphql
query Portefeuille {
  comptesParAgence(agence: "Casablanca Centre") {
    id
    titulaire
    solde
    devise
    transactions { type montant libelle }
  }
  totalSolde(devise: MAD) { count sum average }
}
```

Une transaction met à jour le solde et le journal dans la même transaction JPA. Le solde est verrouillé pendant l’opération de dépôt ou de retrait. Les montants sont stockés en `BigDecimal`. Un compte inactif, un montant hors limites ou un retrait dépassant le solde retourne une erreur GraphQL avec un code métier. Les dates sont retournées au format `AAAA-MM-JJ`.

Pour lancer les quatre tests d’intégration et construire le JAR, utiliser `mvn clean verify`. Les tests couvrent la recherche, les statistiques par devise, la relation compte–transactions, la mise à jour du solde et les erreurs métier.

## Captures d’exécution

![Requête GraphQL et statistiques par devise](captures/01-requete-statistiques.png)

![](captures/02-mutation-retrait.png)
