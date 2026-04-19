package ma.ehei.gi4.service;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Component;

/**
 * Service métier pour le traitement des commandes.
 * Délègue le calcul de la remise à une implémentation de RemiseService.
 *
 * Équivalent de la classe A dans le projet d'origine :
 *   - A dépend de l'interface I
 *   - CommandeService dépend de l'interface RemiseService
 *
 * Par défaut, Spring injecte l'implémentation @Primary (RemiseServiceImpl3 - BDD).
 * On peut forcer une autre implémentation via @Qualifier.
 */
@Component
public class CommandeService {

    private final RemiseService remiseService;

    /**
     * Injection par constructeur (bonne pratique Spring).
     * Sans @Qualifier → Spring choisit @Primary = RemiseServiceImpl3 (BDD H2)
     * Avec @Qualifier("remiseFixe")   → RemiseServiceImpl1
     * Avec @Qualifier("remiseTranche") → RemiseServiceImpl2
     * Avec @Qualifier("remiseBDD")    → RemiseServiceImpl3
     */
    @Autowired
    public CommandeService(RemiseService remiseService) {
        this.remiseService = remiseService;
    }

    /**
     * Calcule le montant final après application de la remise.
     *
     * @param montantBrut Montant avant remise
     * @return Montant après remise
     */
    public double traiterCommande(double montantBrut) {
        System.out.println("\n>>> Traitement commande : montant brut = " + montantBrut + " DH");

        double taux = remiseService.calculerTaux(montantBrut);
        double remise = montantBrut * taux;
        double montantNet = montantBrut - remise;

        System.out.println("    Taux de remise  : " + (taux * 100) + "%");
        System.out.println("    Montant remisé  : -" + remise + " DH");
        System.out.println("    Montant net     : " + montantNet + " DH");

        return montantNet;
    }
}
