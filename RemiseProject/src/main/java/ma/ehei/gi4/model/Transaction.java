package ma.ehei.gi4.model;

import java.time.LocalDateTime;

/**
 * Entité représentant une ligne dans la table TRANSACTION.
 * Enregistre la trace de chaque calcul de remise effectué.
 */
public class Transaction {

    private Long          id;
    private LocalDateTime date;
    private double        montantAvant;   // Montant brut avant remise
    private double        montantApres;   // Montant net après remise
    private Long          remiseId;       // Clé étrangère → table REMISE

    // ─── Constructeurs ───────────────────────────────────────────────────────

    public Transaction() {}

    /** Constructeur pour créer une transaction avant insertion en BDD (sans id). */
    public Transaction(LocalDateTime date, double montantAvant,
                       double montantApres, Long remiseId) {
        this.date         = date;
        this.montantAvant = montantAvant;
        this.montantApres = montantApres;
        this.remiseId     = remiseId;
    }

    // ─── Getters / Setters ───────────────────────────────────────────────────

    public Long getId()                       { return id; }
    public void setId(Long id)                { this.id = id; }

    public LocalDateTime getDate()            { return date; }
    public void setDate(LocalDateTime date)   { this.date = date; }

    public double getMontantAvant()           { return montantAvant; }
    public void setMontantAvant(double v)     { this.montantAvant = v; }

    public double getMontantApres()           { return montantApres; }
    public void setMontantApres(double v)     { this.montantApres = v; }

    public Long getRemiseId()                 { return remiseId; }
    public void setRemiseId(Long remiseId)    { this.remiseId = remiseId; }

    // ─── toString ────────────────────────────────────────────────────────────

    @Override
    public String toString() {
        return "Transaction{id=" + id
                + ", date=" + date
                + ", montantAvant=" + montantAvant + " DH"
                + ", montantApres=" + montantApres + " DH"
                + ", remiseId=" + remiseId + "}";
    }
}
