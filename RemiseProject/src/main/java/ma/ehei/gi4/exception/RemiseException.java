package ma.ehei.gi4.exception;

/**
 * Exception métier levée lorsque le montant fourni est invalide (≤ 0).
 *
 * Hérite de RuntimeException (exception non vérifiée) :
 *   → Pas besoin de la déclarer dans les signatures de méthodes.
 *   → Conforme aux bonnes pratiques Spring.
 */
public class RemiseException extends RuntimeException {

    private final double montantInvalide;

    public RemiseException(double montant) {
        super("Montant invalide : " + montant
                + " DH. Le montant doit être strictement supérieur à 0.");
        this.montantInvalide = montant;
    }

    public double getMontantInvalide() {
        return montantInvalide;
    }
}
