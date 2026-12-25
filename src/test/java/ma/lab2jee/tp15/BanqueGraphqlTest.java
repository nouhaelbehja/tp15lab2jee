package ma.lab2jee.tp15;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.util.Map;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
class BanqueGraphqlTest {

    @Autowired MockMvc web;
    @Autowired ObjectMapper json;

    @Test
    void exposeRechercheRelationsEtStatistiquesParDevise() throws Exception {
        var resultat = executer("""
                {
                  comptesParAgence(agence: "casablanca centre") {
                    titulaire agence devise transactions { type libelle }
                  }
                  totalSolde(devise: EUR) { devise count sum average }
                  transactionStats(devise: USD) { count sumDepots sumRetraits }
                }
                """, Map.of());

        assertThat(resultat.has("errors")).isFalse();
        var data = resultat.path("data");
        assertThat(data.at("/comptesParAgence/0/titulaire").asText()).isEqualTo("Amal Idrissi");
        assertThat(data.at("/comptesParAgence/0/transactions/0/type").asText()).isEqualTo("RETRAIT");
        assertThat(data.at("/totalSolde/count").asInt()).isEqualTo(1);
        assertThat(data.at("/totalSolde/average").decimalValue()).isEqualByComparingTo("1250.50");
        assertThat(data.at("/transactionStats/sumDepots").asInt()).isZero();
    }

    @Test
    void debitEtJournalSontModifiesEnsemble() throws Exception {
        String id = creerCompte(true);
        var operation = mouvement(id, 42.50, "RETRAIT");

        assertThat(operation.has("errors")).isFalse();
        assertThat(operation.at("/data/addTransaction/compte/solde").decimalValue()).isEqualByComparingTo("57.50");
        var lecture = executer("""
                query($id: ID!) {
                  compteTransactions(id: $id) { montant type libelle date }
                  compteById(id: $id) { solde }
                }
                """, Map.of("id", id));
        assertThat(lecture.at("/data/compteTransactions/0/montant").decimalValue()).isEqualByComparingTo("42.50");
        assertThat(lecture.at("/data/compteById/solde").decimalValue()).isEqualByComparingTo("57.50");
    }

    @Test
    void refuseUnRetraitAuDelaDuSoldeSansModifierLHistoire() throws Exception {
        String id = creerCompte(true);
        var resultat = mouvement(id, 150.0, "RETRAIT");

        assertThat(resultat.at("/errors/0/extensions/code").asText()).isEqualTo("SOLDE_INSUFFISANT");

        var compte = executer("""
                query($id: ID!) { compteById(id: $id) { solde transactions { id } } }
                """, Map.of("id", id));
        assertThat(compte.at("/data/compteById/solde").decimalValue()).isEqualByComparingTo("100.00");
        assertThat(compte.at("/data/compteById/transactions").size()).isZero();
    }

    @Test
    void distingueCompteInconnuEtCompteInactif() throws Exception {
        var absent = executer("{ compteById(id: 999999) { id } }", Map.of());
        assertThat(absent.at("/errors/0/extensions/code").asText()).isEqualTo("COMPTE_INTROUVABLE");

        String id = creerCompte(false);
        var inactif = mouvement(id, 10.0, "DEPOT");
        assertThat(inactif.at("/errors/0/extensions/code").asText()).isEqualTo("COMPTE_INACTIF");
    }

    private String creerCompte(boolean actif) throws Exception {
        var reponse = executer("""
                mutation($actif: Boolean!) {
                  saveCompte(compte: { solde: 100.0, dateCreation: "2025-04-01", type: COURANT,
                  titulaire: "Profil Test", agence: "Agence Test", actif: $actif }) { id devise }
                }
                """, Map.of("actif", actif));
        assertThat(reponse.has("errors")).isFalse();
        assertThat(reponse.at("/data/saveCompte/devise").asText()).isEqualTo("MAD");
        return reponse.at("/data/saveCompte/id").asText();
    }

    private JsonNode mouvement(String id, double montant, String type) throws Exception {
        return executer("""
                mutation($id: ID!, $montant: Float!, $type: TypeTransaction!) {
                  addTransaction(transaction: { compteId: $id, montant: $montant, date: "2025-05-01",
                    type: $type, libelle: "Opération test" }) { id compte { id solde } }
                }
                """, Map.of("id", id, "montant", montant, "type", type));
    }

    private JsonNode executer(String requete, Map<String, Object> variables) throws Exception {
        byte[] reponse = web.perform(post("/graphql").contentType(MediaType.APPLICATION_JSON)
                        .content(json.writeValueAsBytes(Map.of("query", requete, "variables", variables))))
                .andExpect(status().isOk()).andReturn().getResponse().getContentAsByteArray();
        return json.readTree(reponse);
    }
}
