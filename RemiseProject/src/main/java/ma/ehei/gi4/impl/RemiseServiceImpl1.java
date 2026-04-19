package ma.ehei.gi4.impl;

import ma.ehei.gi4.model.Transaction;
import ma.ehei.gi4.service.RemiseService;
import ma.ehei.gi4.service.TransactionService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;

/**
 * Implémentation 1 : Taux de remise FIXE (10% pour tout montant).
 * C'est la première implémentation, la plus simple.
 * Les calculs sont tracés via TransactionService.
 */
@Service("remiseFixe")
public class RemiseServiceImpl1 implements RemiseService {

    private static final double TAUX_FIXE = 0.10; // 10%
    private final TransactionService transactionService;

    @Autowired
    public RemiseServiceImpl1(TransactionService transactionService) {
        this.transactionService = transactionService;
    }

    @Override
    public double calculerTaux(double montant) {
        System.out.println("[RemiseServiceImpl1] Taux fixe appliqué : " + (TAUX_FIXE * 100) + "%");
        
        // Traçabilité : sauvegarde de la transaction
        double montantApres = montant - (montant * TAUX_FIXE);
        Transaction trace = new Transaction(
                LocalDateTime.now(), montant, montantApres, 1L); // remiseId = 1 pour taux fixe
        Long transactionId = transactionService.save(trace);
        
        System.out.println("[RemiseServiceImpl1] Montant=" + montant
                + " DH → Taux fixe : " + (TAUX_FIXE * 100) + "% | Transaction#" + transactionId);
        return TAUX_FIXE;
    }
}
