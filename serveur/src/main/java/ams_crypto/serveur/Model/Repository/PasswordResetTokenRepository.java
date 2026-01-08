package ams_crypto.serveur.Model.Repository;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import ams_crypto.serveur.Model.Entity.PasswordResetToken;

@Repository
public interface PasswordResetTokenRepository extends JpaRepository<PasswordResetToken, Long> {
    
    Optional<PasswordResetToken> findByToken(String token);
    
    @Query("SELECT t FROM PasswordResetToken t WHERE t.utilisateur.id = :userId AND t.utilise = false ORDER BY t.dateExpiration DESC")
    Optional<PasswordResetToken> findValidTokenByUserId(@Param("userId") Long userId);
    
    @Modifying
    @Query("DELETE FROM PasswordResetToken t WHERE t.utilisateur.id = :userId")
    void deleteByUtilisateurId(@Param("userId") Long userId);
    
    @Modifying
    @Query("DELETE FROM PasswordResetToken t WHERE t.dateExpiration < CURRENT_TIMESTAMP")
    void deleteExpiredTokens();
}