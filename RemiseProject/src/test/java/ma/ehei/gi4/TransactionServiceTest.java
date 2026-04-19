package ma.ehei.gi4;

import ma.ehei.gi4.exception.RemiseException;
import ma.ehei.gi4.impl.TransactionServiceImpl;
import ma.ehei.gi4.model.Transaction;
import org.junit.Before;
import org.junit.Test;
import org.mockito.ArgumentCaptor;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.PreparedStatementCreator;
import org.springframework.jdbc.support.GeneratedKeyHolder;
import org.springframework.jdbc.support.KeyHolder;

import java.time.LocalDateTime;

import static org.junit.Assert.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

/**
 * TUA (Tests Unitaires et d'Acceptation) pour TransactionService.
 *
 * Couverture :
 *   ✔ save()       cas nominal
 *   ✔ save()       montant ≤ 0 → RemiseException
 *   ✔ update()     cas nominal
 *   ✔ update()     montant ≤ 0 → RemiseException
 *   ✔ deleteById() cas nominal
 *
 * On utilise Mockito pour simuler JdbcTemplate
 * → tests rapides, sans vraie BDD.
 */
public class TransactionServiceTest {

    // ── Dépendances mockées ──────────────────────────────────────────────────
    private JdbcTemplate         jdbcTemplateMock;
    private TransactionServiceImpl transactionService;

    @Before
    public void setUp() {
        jdbcTemplateMock   = mock(JdbcTemplate.class);
        transactionService = new TransactionServiceImpl(jdbcTemplateMock);
    }

    // ════════════════════════════════════════════════════════════════════════
    //  Tests de save()
    // ════════════════════════════════════════════════════════════════════════

    /**
     * CAS NOMINAL : save() avec un montant valide.
     * Vérifie que jdbcTemplate.update() est appelé une fois
     * et que l'id généré est affecté à la transaction.
     */
    @Test
    public void testSave_casNominal() {
        // Arrange
        Transaction t = new Transaction(LocalDateTime.now(), 2000.0, 1900.0, 1L);

        // Simuler l'id généré = 42
        KeyHolder keyHolder = new GeneratedKeyHolder();
        doAnswer(invocation -> {
            KeyHolder kh = invocation.getArgument(1);
            // On simule l'injection de la clé générée
            java.lang.reflect.Field f = GeneratedKeyHolder.class.getDeclaredField("keyList");
            f.setAccessible(true);
            java.util.List<java.util.Map<String, Object>> list = new java.util.ArrayList<>();
            list.add(java.util.Collections.singletonMap("id", 42L));
            f.set(kh, list);
            return 1; // 1 ligne insérée
        }).when(jdbcTemplateMock).update(
                any(PreparedStatementCreator.class),
                any(KeyHolder.class)
        );

        // Act
        Long idRetourne = transactionService.save(t);

        // Assert
        assertNotNull("L'id retourné ne doit pas être null", idRetourne);
        assertEquals("L'id généré doit être 42", Long.valueOf(42), idRetourne);
        verify(jdbcTemplateMock, times(1))
                .update(any(PreparedStatementCreator.class), any(KeyHolder.class));
    }

    /**
     * CAS EXCEPTION : save() avec montant = 0 → RemiseException.
     */
    @Test(expected = RemiseException.class)
    public void testSave_montantZero_leveRemiseException() {
        Transaction t = new Transaction(LocalDateTime.now(), 0.0, 0.0, 1L);
        transactionService.save(t); // doit lever RemiseException
    }

    /**
     * CAS EXCEPTION : save() avec montant négatif → RemiseException.
     */
    @Test(expected = RemiseException.class)
    public void testSave_montantNegatif_leveRemiseException() {
        Transaction t = new Transaction(LocalDateTime.now(), -500.0, -500.0, 1L);
        transactionService.save(t);
    }

    /**
     * Vérifie le message de RemiseException.
     */
    @Test
    public void testSave_remiseException_messageCorrect() {
        Transaction t = new Transaction(LocalDateTime.now(), -100.0, -100.0, 1L);
        try {
            transactionService.save(t);
            fail("RemiseException attendue");
        } catch (RemiseException e) {
            assertEquals("Le montant invalide dans l'exception doit être -100.0",
                    -100.0, e.getMontantInvalide(), 0.001);
            assertTrue("Le message doit mentionner le montant invalide",
                    e.getMessage().contains("-100.0"));
        }
    }

    // ════════════════════════════════════════════════════════════════════════
    //  Tests de update()
    // ════════════════════════════════════════════════════════════════════════

    /**
     * CAS NOMINAL : update() avec des données valides.
     * Vérifie que jdbcTemplate.update(sql, args...) est bien appelé.
     */
    @Test
    public void testUpdate_casNominal() {
        // Arrange
        Transaction t = new Transaction(LocalDateTime.now(), 5000.0, 4500.0, 2L);
        t.setId(10L);
        when(jdbcTemplateMock.update(anyString(), any(), anyDouble(), anyDouble(), any(), anyLong()))
                .thenReturn(1);

        // Act
        transactionService.update(t); // ne doit pas lever d'exception

        // Assert
        verify(jdbcTemplateMock, times(1))
                .update(anyString(), any(), anyDouble(), anyDouble(), any(), anyLong());
    }

    /**
     * CAS EXCEPTION : update() avec montant ≤ 0 → RemiseException.
     */
    @Test(expected = RemiseException.class)
    public void testUpdate_montantInvalide_leveRemiseException() {
        Transaction t = new Transaction(LocalDateTime.now(), -1.0, -1.0, 1L);
        t.setId(5L);
        transactionService.update(t);
    }

    // ════════════════════════════════════════════════════════════════════════
    //  Tests de deleteById()
    // ════════════════════════════════════════════════════════════════════════

    /**
     * CAS NOMINAL : deleteById() doit appeler jdbcTemplate.update avec le bon id.
     */
    @Test
    public void testDeleteById_casNominal() {
        // Arrange
        when(jdbcTemplateMock.update(anyString(), eq(99L))).thenReturn(1);

        // Act
        transactionService.deleteById(99L);

        // Assert : vérifie que la requête DELETE a bien été exécutée avec id=99
        ArgumentCaptor<Long> idCaptor = ArgumentCaptor.forClass(Long.class);
        verify(jdbcTemplateMock, times(1)).update(anyString(), idCaptor.capture());
        assertEquals("L'id passé à DELETE doit être 99", Long.valueOf(99), idCaptor.getValue());
    }
}
