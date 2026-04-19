package ma.ehei.gi4.impl;

import ma.ehei.gi4.model.Transaction;
import ma.ehei.gi4.service.RemiseService;
import ma.ehei.gi4.service.TransactionService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;

/**
 * Implémentation 2 : Taux de remise calculé par TRANCHES codées en dur.
 * Simule une logique métier sans base de données.
 * Les calculs sont tracés via TransactionService.
 *
 *  Montant < 1000 DH      → 0%
 *  1000 ≤ Montant < 5000  → 5%
 *  5000 ≤ Montant < 10000 → 10%
 *  Montant ≥ 10000        → 15%
 */
@Service("remiseTranche")
public class RemiseServiceImpl2 implements RemiseService {

    private final TransactionService transactionService;

    @Autowired
    public RemiseServiceImpl2(TransactionService transactionService) {
        this.transactionService = transactionService;
    }

    @Override
    public double calculerTaux(double montant) {
        double taux;
        long remiseId;

        if (montant < 1000) {
            taux = 0.00;
            remiseId = 2L; // remiseId pour 0%
        } else if (montant < 5000) {
            taux = 0.05;
            remiseId = 3L; // remiseId pour 5%
        } else if (montant < 10000) {
            taux = 0.10;
            remiseId = 4L; // remiseId pour 10%
        } else {
            taux = 0.15;
            remiseId = 5L; // remiseId pour 15%
        }

        System.out.println("[RemiseServiceImpl2] Montant=" + montant
                + " DH → Taux tranche (codé en dur) : " + (taux * 100) + "%");
        
        // Traçabilité : sauvegarde de la transaction
        double montantApres = montant - (montant * taux);
        Transaction trace = new Transaction(
                LocalDateTime.now(), montant, montantApres, remiseId);
        Long transactionId = transactionService.save(trace);
        
        System.out.println("[RemiseServiceImpl2] Transaction#" + transactionId
                + " enregistrée avec succès.");
        return taux;
    }
}
