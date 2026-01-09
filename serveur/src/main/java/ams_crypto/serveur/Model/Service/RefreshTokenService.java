package ams_crypto.serveur.Model.Service;

import ams_crypto.serveur.Model.Entity.RefreshToken;
import ams_crypto.serveur.Model.Entity.Utilisateur;
import ams_crypto.serveur.Model.Repository.RefreshTokenRepository;
import ams_crypto.serveur.Model.Repository.UtilisateurRepository;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.Optional;
import java.util.UUID;

@Service
public class RefreshTokenService {

    @Value("${jwt.refreshExpiration}")
    private Long refreshTokenDurationMs;
    private final RefreshTokenRepository refreshTokenRepository;
    private final UtilisateurRepository utilisateurRepository;

    public RefreshTokenService(RefreshTokenRepository refreshTokenRepository, UtilisateurRepository utilisateurRepository) {
        this.refreshTokenRepository = refreshTokenRepository;
        this.utilisateurRepository = utilisateurRepository;
    }

    /**
     * Recherche un refresh token par sa chaîne de caractères
     */
    public Optional<RefreshToken> findByToken(String token) {
        return refreshTokenRepository.findByToken(token);
    }

    /**
     * Crée un nouveau refresh token pour un utilisateur donné
     */
    @Transactional
    public RefreshToken createRefreshToken(Long userId) {
        Utilisateur utilisateur = utilisateurRepository.findById(userId).get();
        
        // Optionnel : on nettoie les anciens tokens de l'utilisateur avant d'en créer un nouveau
        refreshTokenRepository.deleteByUtilisateur(utilisateur);

        RefreshToken refreshToken = new RefreshToken();
        refreshToken.setUtilisateur(utilisateur);
        refreshToken.setExpiryDate(Instant.now().plusMillis(refreshTokenDurationMs));
        refreshToken.setToken(UUID.randomUUID().toString());

        return refreshTokenRepository.save(refreshToken);
    }

    /**
     * Vérifie si le token a expiré et le supprime si c'est le cas
     */
    public RefreshToken verifyExpiration(RefreshToken token) {
        if (token.getExpiryDate().compareTo(Instant.now()) < 0) {
            refreshTokenRepository.delete(token);
            throw new RuntimeException("Le refresh token a expiré. Veuillez vous reconnecter.");
        }
        return token;
    }

    /**
     * Recherche un refresh token par l'ID utilisateur
     */
    public Optional<RefreshToken> findByUserId(Long userId) {
        return refreshTokenRepository.findByUtilisateurId(userId);
    }
}