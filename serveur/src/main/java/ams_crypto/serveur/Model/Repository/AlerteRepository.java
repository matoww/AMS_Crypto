package ams_crypto.serveur.Model.Repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import ams_crypto.serveur.Model.Entity.Alerte;

@Repository
public interface AlerteRepository extends JpaRepository<Alerte, Long> {
    
    // Récupérer toutes les alertes d'un utilisateur
    @Query("SELECT a FROM Alerte a WHERE a.utilisateur.id = :userId ORDER BY a.dateCreation DESC")
    List<Alerte> findByUtilisateurId(@Param("userId") Long userId);
    
    // Récupérer les alertes actives d'un utilisateur
    @Query("SELECT a FROM Alerte a WHERE a.utilisateur.id = :userId AND a.active = true ORDER BY a.dateCreation DESC")
    List<Alerte> findActiveByUtilisateurId(@Param("userId") Long userId);
    
    // Récupérer toutes les alertes actives (pour le traitement batch)
    @Query("SELECT a FROM Alerte a WHERE a.active = true AND a.declenchee = false")
    List<Alerte> findAllActiveNonTriggered();
    
    // Récupérer les alertes actives pour une crypto spécifique
    @Query("SELECT a FROM Alerte a WHERE a.cryptoMonnaie.nom = :cryptoName AND a.active = true AND a.declenchee = false")
    List<Alerte> findActiveByCryptoName(@Param("cryptoName") String cryptoName);
    
    // Récupérer les alertes d'un utilisateur pour une crypto spécifique
    @Query("SELECT a FROM Alerte a WHERE a.utilisateur.id = :userId AND a.cryptoMonnaie.nom = :cryptoName ORDER BY a.dateCreation DESC")
    List<Alerte> findByUtilisateurIdAndCryptoName(@Param("userId") Long userId, @Param("cryptoName") String cryptoName);
    
    // Compter les alertes actives d'un utilisateur
    @Query("SELECT COUNT(a) FROM Alerte a WHERE a.utilisateur.id = :userId AND a.active = true")
    Long countActiveByUtilisateurId(@Param("userId") Long userId);
}
