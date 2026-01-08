package ams_crypto.serveur.Model.Repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import ams_crypto.serveur.Model.Entity.Favori;

@Repository
public interface FavoriRepository extends JpaRepository<Favori, Long> {
    
    @Query("SELECT f FROM Favori f WHERE f.utilisateur.id = :userId ORDER BY f.dateAjout DESC")
    List<Favori> findByUtilisateurId(@Param("userId") Long userId);
    
    @Query("SELECT f FROM Favori f WHERE f.utilisateur.id = :userId AND f.cryptoMonnaie.idCrypto = :cryptoId")
    Favori findByUtilisateurIdAndCryptoId(@Param("userId") Long userId, @Param("cryptoId") Long cryptoId);
    
    @Query("SELECT CASE WHEN COUNT(f) > 0 THEN true ELSE false END FROM Favori f WHERE f.utilisateur.id = :userId AND f.cryptoMonnaie.idCrypto = :cryptoId")
    boolean existsByUtilisateurIdAndCryptoId(@Param("userId") Long userId, @Param("cryptoId") Long cryptoId);
    
    @Query("DELETE FROM Favori f WHERE f.utilisateur.id = :userId AND f.cryptoMonnaie.idCrypto = :cryptoId")
    void deleteByUtilisateurIdAndCryptoId(@Param("userId") Long userId, @Param("cryptoId") Long cryptoId);
}