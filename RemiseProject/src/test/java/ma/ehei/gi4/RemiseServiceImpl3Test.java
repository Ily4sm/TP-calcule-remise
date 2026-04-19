package ma.ehei.gi4;

import ma.ehei.gi4.exception.RemiseException;
import ma.ehei.gi4.impl.RemiseServiceImpl3;
import ma.ehei.gi4.impl.TransactionServiceImpl;
import org.junit.Before;
import org.junit.Test;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.datasource.embedded.EmbeddedDatabaseBuilder;
import org.springframework.jdbc.datasource.embedded.EmbeddedDatabaseType;

import javax.sql.DataSource;

import static org.junit.Assert.*;

/**
 * TUA d'intégration pour RemiseServiceImpl3.
 *
 * Utilise une vraie BDD H2 en mémoire (pas de mock)
 * pour valider la lecture des tranches + traçabilité.
 *
 * Couverture :
 *   ✔ montant valide → taux correct retourné
 *   ✔ montant valide → transaction sauvegardée en BDD
 *   ✔ montant ≤ 0   → RemiseException levée
 *   ✔ montant hors tranche → taux 0.0 retourné
 */
public class RemiseServiceImpl3Test {

    private JdbcTemplate     jdbcTemplate;
    private RemiseServiceImpl3 remiseService;

    @Before
    public void setUp() {
        // BDD H2 en mémoire fraîche pour chaque test
        DataSource dataSource = new EmbeddedDatabaseBuilder()
                .setType(EmbeddedDatabaseType.H2)
                .setName("testDB_" + System.nanoTime()) // nom unique par test
                .addScript("classpath:schema.sql")
                .addScript("classpath:data.sql")
                .build();

        jdbcTemplate = new JdbcTemplate(dataSource);
        TransactionServiceImpl transactionService = new TransactionServiceImpl(jdbcTemplate);
        remiseService = new RemiseServiceImpl3(jdbcTemplate, transactionService);
    }

    // ════════════════════════════════════════════════════════════════════════
    //  Cas nominaux
    // ════════════════════════════════════════════════════════════════════════

    @Test
    public void testCalculerTaux_tranche1_taux0() {
        double taux = remiseService.calculerTaux(500); // tranche 0–999 → 0%
        assertEquals(0.00, taux, 0.001);
    }

    @Test
    public void testCalculerTaux_tranche2_taux5pct() {
        double taux = remiseService.calculerTaux(2000); // tranche 1000–4999 → 5%
        assertEquals(0.05, taux, 0.001);
    }

    @Test
    public void testCalculerTaux_tranche3_taux10pct() {
        double taux = remiseService.calculerTaux(7500); // tranche 5000–9999 → 10%
        assertEquals(0.10, taux, 0.001);
    }

    @Test
    public void testCalculerTaux_tranche4_taux15pct() {
        double taux = remiseService.calculerTaux(15000); // tranche ≥ 10000 → 15%
        assertEquals(0.15, taux, 0.001);
    }

    /**
     * Vérifie que la transaction est bien tracée en BDD après un calcul.
     */
    @Test
    public void testCalculerTaux_transactionSauvegardeeEnBDD() {
        remiseService.calculerTaux(2000); // 5% → montant_apres = 1900

        int count = jdbcTemplate.queryForObject(
                "SELECT COUNT(*) FROM TRANSACTION", Integer.class);
        assertEquals("Une transaction doit être enregistrée", 1, count);

        Double montantApres = jdbcTemplate.queryForObject(
                "SELECT montant_apres FROM TRANSACTION WHERE id = 1", Double.class);
        assertEquals("Montant après remise doit être 1900.0", 1900.0, montantApres, 0.001);
    }

    // ════════════════════════════════════════════════════════════════════════
    //  Cas d'exception
    // ════════════════════════════════════════════════════════════════════════

    @Test(expected = RemiseException.class)
    public void testCalculerTaux_montantZero_leveException() {
        remiseService.calculerTaux(0);
    }

    @Test(expected = RemiseException.class)
    public void testCalculerTaux_montantNegatif_leveException() {
        remiseService.calculerTaux(-200);
    }

    /**
     * Montant hors de toute tranche → retourne 0.0 sans exception.
     */
    @Test
    public void testCalculerTaux_horsTrancheConnue_retourneZero() {
        // On insère un montant > montant_max de toutes les tranches
        double taux = remiseService.calculerTaux(1_000_000);
        assertEquals(0.0, taux, 0.001);
    }
}
