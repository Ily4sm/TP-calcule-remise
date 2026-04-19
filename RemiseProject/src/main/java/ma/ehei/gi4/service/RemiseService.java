package ma.ehei.gi4.service;

/**
 * Interface définissant le contrat pour le calcul de remise.
 * Toute implémentation doit fournir une logique de calcul du taux de remise
 * en fonction du montant d'achat.
 */
public interface RemiseService {

    /**
     * Calcule le taux de remise applicable pour un montant donné.
     *
     * @param montant Le montant de la commande (en DH)
     * @return Le taux de remise applicable (ex: 0.10 pour 10%)
     */
    double calculerTaux(double montant);
}
