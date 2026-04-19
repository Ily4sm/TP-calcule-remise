package ma.ehei.gi4;

import ma.ehei.gi4.config.AppConfig;
import ma.ehei.gi4.service.CommandeService;
import org.springframework.context.ApplicationContext;
import org.springframework.context.annotation.AnnotationConfigApplicationContext;

/**
 * Point d'entrée principal de l'application.
 *
 * Démontre les 3 implémentations de RemiseService via le contexte Spring.
 *
 * Architecture identique au projet d'origine :
 *   App  →  ApplicationContext  →  CommandeService  →  RemiseService (I1 / I2 / I3)
 */
public class App {

    public static void main(String[] args) {

        System.out.println("╔══════════════════════════════════════════════╗");
        System.out.println("║  Initialisation du contexte Spring + BDD H2  ║");
        System.out.println("╚══════════════════════════════════════════════╝");

        ApplicationContext context =
                new AnnotationConfigApplicationContext(AppConfig.class);

        // ─────────────────────────────────────────────────────────────────
        // Récupération du CommandeService
        // Spring injecte automatiquement @Primary = RemiseServiceImpl3 (BDD)
        // ─────────────────────────────────────────────────────────────────
        CommandeService commandeService = context.getBean(CommandeService.class);

        System.out.println("\n═══════════════════════════════════════════════");
        System.out.println("  Test avec RemiseServiceImpl3 (BDD H2) [@Primary]");
        System.out.println("═══════════════════════════════════════════════");

        commandeService.traiterCommande(500);     // Tranche 1 → 0%
        commandeService.traiterCommande(2000);    // Tranche 2 → 5%
        commandeService.traiterCommande(7500);    // Tranche 3 → 10%
        commandeService.traiterCommande(15000);   // Tranche 4 → 15%

        System.out.println("\n═══════════════════════════════════════════════");
        System.out.println("  Fin de l'application");
        System.out.println("═══════════════════════════════════════════════");
    }
}
