package ma.ehei.gi4.service;

import ma.ehei.gi4.model.Transaction;

/**
 * Contrat du service de gestion des transactions.
 *
 * Chaque calcul de remise doit être tracé via ce service.
 * Fournit les opérations CRUD de base : save, update, deleteById.
 */
public interface TransactionService {

    /**
     * Persiste une nouvelle transaction en base de données.
     *
     * @param transaction L'objet Transaction à sauvegarder (id doit être null)
     * @return L'id généré automatiquement par la BDD
     * @throws ma.ehei.gi4.exception.RemiseException si montantAvant ≤ 0
     */
    Long save(Transaction transaction);

    /**
     * Met à jour une transaction existante.
     *
     * @param transaction L'objet Transaction avec l'id et les nouvelles valeurs
     * @throws ma.ehei.gi4.exception.RemiseException si montantAvant ≤ 0
     */
    void update(Transaction transaction);

    /**
     * Supprime une transaction par son identifiant.
     *
     * @param id L'identifiant de la transaction à supprimer
     */
    void deleteById(Long id);
}
