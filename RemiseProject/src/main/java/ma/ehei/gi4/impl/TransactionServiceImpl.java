package ma.ehei.gi4.impl;

import ma.ehei.gi4.exception.RemiseException;
import ma.ehei.gi4.model.Transaction;
import ma.ehei.gi4.service.TransactionService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.PreparedStatementCreator;
import org.springframework.jdbc.support.GeneratedKeyHolder;
import org.springframework.jdbc.support.KeyHolder;
import org.springframework.stereotype.Service;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Timestamp;

/**
 * Implémentation de TransactionService.
 *
 * Utilise JdbcTemplate pour toutes les opérations JDBC.
 * Valide que montantAvant > 0 avant toute persistance.
 */
@Service
public class TransactionServiceImpl implements TransactionService {

    private final JdbcTemplate jdbcTemplate;

    @Autowired
    public TransactionServiceImpl(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    // ─────────────────────────────────────────────────────────────────────────
    // save()
    // ─────────────────────────────────────────────────────────────────────────

    /**
     * Sauvegarde une nouvelle transaction.
     * Lève RemiseException si montantAvant ≤ 0.
     * Retourne l'id généré par la BDD (AUTO_INCREMENT).
     */
    @Override
    public Long save(Transaction transaction) {
        // ── Validation métier ──────────────────────────────────────────────
        if (transaction.getMontantAvant() <= 0) {
            throw new RemiseException(transaction.getMontantAvant());
        }

        // ── Insertion avec récupération de la clé générée ─────────────────
        String sql = "INSERT INTO TRANSACTION (date, montant_avant, montant_apres, remise_id) "
                   + "VALUES (?, ?, ?, ?)";

        KeyHolder keyHolder = new GeneratedKeyHolder();

        jdbcTemplate.update((Connection con) -> {
            PreparedStatement ps = con.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS);
            ps.setTimestamp(1, Timestamp.valueOf(transaction.getDate()));
            ps.setDouble(2, transaction.getMontantAvant());
            ps.setDouble(3, transaction.getMontantApres());
            if (transaction.getRemiseId() != null) {
                ps.setLong(4, transaction.getRemiseId());
            } else {
                ps.setNull(4, java.sql.Types.BIGINT);
            }
            return ps;
        }, keyHolder);

        Long generatedId = keyHolder.getKey().longValue();
        transaction.setId(generatedId);

        System.out.println("[TransactionService] SAVE  → " + transaction);
        return generatedId;
    }

    // ─────────────────────────────────────────────────────────────────────────
    // update()
    // ─────────────────────────────────────────────────────────────────────────

    /**
     * Met à jour une transaction existante (identifiée par son id).
     * Lève RemiseException si le nouveau montantAvant ≤ 0.
     */
    @Override
    public void update(Transaction transaction) {
        // ── Validation métier ──────────────────────────────────────────────
        if (transaction.getMontantAvant() <= 0) {
            throw new RemiseException(transaction.getMontantAvant());
        }

        String sql = "UPDATE TRANSACTION "
                   + "SET date = ?, montant_avant = ?, montant_apres = ?, remise_id = ? "
                   + "WHERE id = ?";

        int rows = jdbcTemplate.update(sql,
                Timestamp.valueOf(transaction.getDate()),
                transaction.getMontantAvant(),
                transaction.getMontantApres(),
                transaction.getRemiseId(),
                transaction.getId());

        System.out.println("[TransactionService] UPDATE → " + transaction
                + " (" + rows + " ligne(s) modifiée(s))");
    }

    // ─────────────────────────────────────────────────────────────────────────
    // deleteById()
    // ─────────────────────────────────────────────────────────────────────────

    /**
     * Supprime la transaction dont l'id est fourni.
     */
    @Override
    public void deleteById(Long id) {
        int rows = jdbcTemplate.update("DELETE FROM TRANSACTION WHERE id = ?", id);
        System.out.println("[TransactionService] DELETE → id=" + id
                + " (" + rows + " ligne(s) supprimée(s))");
    }
}
