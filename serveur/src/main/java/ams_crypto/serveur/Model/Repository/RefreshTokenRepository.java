package ams_crypto.serveur.Model.Repository;

import ams_crypto.serveur.Model.Entity.RefreshToken;
import ams_crypto.serveur.Model.Entity.Utilisateur;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface RefreshTokenRepository extends JpaRepository<RefreshToken, Long> {
    Optional<RefreshToken> findByToken(String token);
    
    // Utile pour supprimer l'ancien token lors d'une nouvelle connexion
    void deleteByUtilisateur(Utilisateur utilisateur);

    @Query("SELECT t from RefreshToken t WHERE t.utilisateur.id = :userId and t.expiryDate > CURRENT_TIMESTAMP")
    Optional<RefreshToken> findByUtilisateurId(Long userId);
}