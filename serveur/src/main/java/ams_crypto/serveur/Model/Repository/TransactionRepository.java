package ams_crypto.serveur.Model.Repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import ams_crypto.serveur.Model.Entity.Transaction;

@Repository
public interface TransactionRepository extends JpaRepository<Transaction, Long> {
    
    @Query("SELECT t.portefeuille FROM Transaction t WHERE t.idTransaction = :id")
    Long findPortefeuilleByTransactionId(Long id);

    @Query("SELECT t FROM Transaction t WHERE t.portefeuille.idPortefeuille = :idPortefeuille ORDER BY t.date DESC")
    List<Transaction> findAllByPortefeuilleId(Long idPortefeuille);
    
    /**
     * Calcule le prix d'achat moyen pour une crypto donnée dans un portefeuille
     * Utilise uniquement les transactions d'achat
     */
    @Query("SELECT CASE WHEN SUM(t.nombre) > 0 THEN SUM(t.montantTotal) / SUM(t.nombre) ELSE 0 END " +
           "FROM Transaction t " +
           "WHERE t.portefeuille.idPortefeuille = :portefeuilleId " +
           "AND t.cryptoMonnaie.idCrypto = :cryptoId " +
           "AND t.typeTransaction = 'Achat'")
    Double calculateAverageBuyPrice(
        @Param("portefeuilleId") Long portefeuilleId, 
        @Param("cryptoId") Long cryptoId
    );
}
