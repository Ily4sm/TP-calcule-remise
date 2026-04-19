package ma.ehei.gi4.model;

/**
 * Entité représentant une ligne dans la table REMISE.
 * Enregistre les tranches de remise (montants min/max et taux associé).
 */
public class Remise {

    private Long   id;
    private double montantMin;
    private double montantMax;
    private double taux;

    // ─── Constructeurs ───────────────────────────────────────────────────────

    public Remise() {}

    public Remise(Long id, double montantMin, double montantMax, double taux) {
        this.id = id;
        this.montantMin = montantMin;
        this.montantMax = montantMax;
        this.taux = taux;
    }

    // ─── Getters / Setters ───────────────────────────────────────────────────

    public Long getId()                   { return id; }
    public void setId(Long id)            { this.id = id; }

    public double getMontantMin()         { return montantMin; }
    public void setMontantMin(double v)   { this.montantMin = v; }

    public double getMontantMax()         { return montantMax; }
    public void setMontantMax(double v)   { this.montantMax = v; }

    public double getTaux()               { return taux; }
    public void setTaux(double taux)      { this.taux = taux; }

    // ─── toString ────────────────────────────────────────────────────────────

    @Override
    public String toString() {
        return "Remise{" +
                "id=" + id +
                ", montantMin=" + montantMin +
                ", montantMax=" + montantMax +
                ", taux=" + taux +
                '}';
    }
}
