package ma.ehei.gi4.impl;

import ma.ehei.gi4.exception.RemiseException;
import ma.ehei.gi4.model.Remise;
import ma.ehei.gi4.model.Transaction;
import ma.ehei.gi4.service.RemiseService;
import ma.ehei.gi4.service.TransactionService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Primary;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.stereotype.Service;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDateTime;

/**
 * Implémentation 3 : Taux de remise calculé à partir de la BASE DE DONNÉES H2.
 *
 * Chaque calcul est tracé en BDD via TransactionService.
 * Lève RemiseException si le montant est ≤ 0.
 *
 * @Primary → injectée par défaut quand aucun @Qualifier n'est précisé.
 */
@Service("remiseBDD")
@Primary
public class RemiseServiceImpl3 implements RemiseService {

    private final JdbcTemplate      jdbcTemplate;
    private final TransactionService transactionService;

    // ─── RowMapper pour mapper les lignes Remise ────────────────────────────
    private static final RowMapper<Remise> REMISE_ROW_MAPPER = 
        (ResultSet rs, int rowNum) -> {
            try {
                return new Remise(
                    rs.getLong("id"),
                    rs.getDouble("montant_min"),
                    rs.getDouble("montant_max"),
                    rs.getDouble("taux")
                );
            } catch (SQLException e) {
                throw new RuntimeException("Erreur lors du mapping de Remise", e);
            }
        };

    @Autowired
    public RemiseServiceImpl3(JdbcTemplate jdbcTemplate,
                              TransactionService transactionService) {
        this.jdbcTemplate       = jdbcTemplate;
        this.transactionService = transactionService;
    }

    @Override
    public double calculerTaux(double montant) {

        // ── 1. Validation métier ───────────────────────────────────────────
        if (montant <= 0) {
            throw new RemiseException(montant);
        }

        // ── 2. Recherche de la tranche en BDD avec RowMapper ───────────────
        String sql = "SELECT id, montant_min, montant_max, taux FROM Remise "
                   + "WHERE montant_min <= ? AND montant_max >= ?";

        Remise remise;
        try {
            remise = jdbcTemplate.queryForObject(sql, REMISE_ROW_MAPPER, montant, montant);
        } catch (org.springframework.dao.EmptyResultDataAccessException e) {
            System.out.println("[RemiseServiceImpl3] Aucune tranche pour montant=" + montant);
            return 0.0;
        }

        // ── 3. Traçabilité : sauvegarde de la transaction ─────────────────
        double montantApres = montant - (montant * remise.getTaux());
        Transaction trace = new Transaction(
                LocalDateTime.now(), montant, montantApres, remise.getId());
        transactionService.save(trace);

        System.out.println("[RemiseServiceImpl3] Montant=" + montant
                + " DH → Taux BDD H2 : " + (remise.getTaux() * 100) + "% | Transaction#" + trace.getId());
        return remise.getTaux();
    }
}
