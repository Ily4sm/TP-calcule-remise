package ma.ehei.gi4;

import ma.ehei.gi4.config.AppConfig;
import ma.ehei.gi4.exception.RemiseException;
import ma.ehei.gi4.model.Transaction;
import ma.ehei.gi4.service.TransactionService;
import org.springframework.context.ApplicationContext;
import org.springframework.context.annotation.AnnotationConfigApplicationContext;
import org.springframework.jdbc.core.JdbcTemplate;

import java.time.LocalDateTime;

/**
 * Classe principale de démonstration.
 *
 * Enchaîne le cycle complet :
 *   1. Création d'une remise (nouvelle tranche en BDD)
 *   2. Calcul avec traçabilité automatique (→ Transaction sauvegardée)
 *   3. Modification de la transaction tracée
 *   4. Suppression de la transaction
 *   5. Démonstration de RemiseException (montant invalide)
 */
public class Main {

    public static void main(String[] args) {

        banner("Démarrage du contexte Spring + BDD H2");
        ApplicationContext ctx =
                new AnnotationConfigApplicationContext(AppConfig.class);

        JdbcTemplate     jdbc               = ctx.getBean(JdbcTemplate.class);
        TransactionService transactionService = ctx.getBean(TransactionService.class);

        // ══════════════════════════════════════════════════════════════════
        //  ÉTAPE 1 — Création d'une nouvelle tranche de remise en BDD
        // ══════════════════════════════════════════════════════════════════
        banner("ÉTAPE 1 : Création d'une nouvelle tranche de Remise");

        jdbc.update(
            "INSERT INTO Remise (montant_min, montant_max, taux) VALUES (?, ?, ?)",
            20000, 50000, 0.20  // Tranche 5 : 20000–50000 DH → 20%
        );

        Long remiseId = jdbc.queryForObject(
            "SELECT id FROM Remise WHERE montant_min = 20000", Long.class);

        System.out.println("  → Nouvelle remise créée avec id = " + remiseId
                + " (20% pour 20 000–50 000 DH)");

        // ══════════════════════════════════════════════════════════════════
        //  ÉTAPE 2 — Calcul de remise → Transaction tracée automatiquement
        // ══════════════════════════════════════════════════════════════════
        banner("ÉTAPE 2 : Calcul de remise (montant = 25 000 DH)");

        Transaction trace = new Transaction(
                LocalDateTime.now(),
                25_000.0,
                25_000.0 * (1 - 0.20),  // 25000 - 20% = 20000
                remiseId
        );
        Long transactionId = transactionService.save(trace);
        System.out.println("  → Transaction sauvegardée : " + trace);

        // Vérification en BDD
        int count = jdbc.queryForObject(
            "SELECT COUNT(*) FROM TRANSACTION WHERE id = ?", Integer.class, transactionId);
        System.out.println("  → Vérification BDD : " + count + " enregistrement(s) trouvé(s)");

        // ══════════════════════════════════════════════════════════════════
        //  ÉTAPE 3 — Modification de la transaction
        // ══════════════════════════════════════════════════════════════════
        banner("ÉTAPE 3 : Modification de la transaction id=" + transactionId);

        trace.setMontantAvant(30_000.0);
        trace.setMontantApres(30_000.0 * (1 - 0.20)); // 24 000
        trace.setDate(LocalDateTime.now());
        transactionService.update(trace);
        System.out.println("  → Transaction mise à jour : " + trace);

        // ══════════════════════════════════════════════════════════════════
        //  ÉTAPE 4 — Suppression de la transaction
        // ══════════════════════════════════════════════════════════════════
        banner("ÉTAPE 4 : Suppression de la transaction id=" + transactionId);

        transactionService.deleteById(transactionId);

        int countApres = jdbc.queryForObject(
            "SELECT COUNT(*) FROM TRANSACTION WHERE id = ?", Integer.class, transactionId);
        System.out.println("  → Vérification BDD après suppression : "
                + countApres + " enregistrement(s) (attendu : 0)");

        // ══════════════════════════════════════════════════════════════════
        //  ÉTAPE 5 — Démonstration de RemiseException (montant ≤ 0)
        // ══════════════════════════════════════════════════════════════════
        banner("ÉTAPE 5 : Test RemiseException (montant = -100 DH)");

        try {
            Transaction invalide = new Transaction(
                    LocalDateTime.now(), -100.0, -100.0, remiseId);
            transactionService.save(invalide); // doit lever RemiseException
        } catch (RemiseException e) {
            System.out.println("  ✔ RemiseException interceptée !");
            System.out.println("    Message : " + e.getMessage());
        }

        banner("Fin de la démonstration");
    }

    // ─── Utilitaire d'affichage ───────────────────────────────────────────────
    private static void banner(String titre) {
        System.out.println("\n╔══════════════════════════════════════════════════╗");
        System.out.printf( "║  %-48s║%n", titre);
        System.out.println("╚══════════════════════════════════════════════════╝");
    }
}
