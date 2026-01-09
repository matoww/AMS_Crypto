package ams_crypto.serveur.Model.Service;

import java.util.UUID;

import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import ams_crypto.serveur.Model.Entity.PasswordResetToken;
import ams_crypto.serveur.Model.Entity.Utilisateur;
import ams_crypto.serveur.Model.Repository.PasswordResetTokenRepository;
import ams_crypto.serveur.Model.Repository.UtilisateurRepository;
import jakarta.mail.MessagingException;

@Service
public class PasswordResetTokenService {
    
    private final PasswordResetTokenRepository tokenRepository;
    private final UtilisateurRepository utilisateurRepository;
    private final EmailService emailService;
    private final PasswordEncoder passwordEncoder;
    
    public PasswordResetTokenService(PasswordResetTokenRepository tokenRepository,
                                     UtilisateurRepository utilisateurRepository,
                                     EmailService emailService,
                                     PasswordEncoder passwordEncoder) {
        this.tokenRepository = tokenRepository;
        this.utilisateurRepository = utilisateurRepository;
        this.emailService = emailService;
        this.passwordEncoder = passwordEncoder;
    }
    
    /**
     * Initie une demande de réinitialisation de mot de passe
     * @return true si l'email a été envoyé, false sinon
     */
    @Transactional
    public boolean initiatePasswordReset(String email) {
        Utilisateur user = utilisateurRepository.findByEmail(email);
        
        if (user == null) {
            // Ne pas révéler si l'email existe ou non pour des raisons de sécurité
            // On retourne true quand même pour ne pas donner d'indication
            return true;
        }
        
        // Supprimer les anciens tokens de cet utilisateur
        tokenRepository.deleteByUtilisateurId(user.getId());
        
        // Générer un nouveau token
        String token = generateToken();
        PasswordResetToken resetToken = new PasswordResetToken(token, user);
        tokenRepository.save(resetToken);
        
        // Envoyer l'email
        try {
            emailService.sendPasswordResetEmail(user.getEmail(), token, user.getNomUtilisateur());
            return true;
        } catch (MessagingException e) {
            System.err.println("Erreur envoi email: " + e.getMessage());
            return false;
        }
    }
    
    /**
     * Vérifie si un token est valide
     */
    public boolean validateToken(String token) {
        return tokenRepository.findByToken(token)
            .map(PasswordResetToken::isValid)
            .orElse(false);
    }
    
    /**
     * Réinitialise le mot de passe avec un token valide
     */
    @Transactional
    public boolean resetPassword(String token, String newPassword) {
        PasswordResetToken resetToken = tokenRepository.findByToken(token).orElse(null);
        
        if (resetToken == null || !resetToken.isValid()) {
            return false;
        }
        
        // Mettre à jour le mot de passe
        Utilisateur user = resetToken.getUtilisateur();
        user.setMotDePasse(passwordEncoder.encode(newPassword));
        utilisateurRepository.save(user);
        
        // Marquer le token comme utilisé
        resetToken.setUtilise(true);
        tokenRepository.save(resetToken);
        
        return true;
    }
    
    /**
     * Génère un token unique
     */
    private String generateToken() {
        return UUID.randomUUID().toString().replace("-", "") + 
               UUID.randomUUID().toString().replace("-", "").substring(0, 16);
    }
    
    /**
     * Nettoie les tokens expirés (à appeler périodiquement)
     */
    @Transactional
    public void cleanupExpiredTokens() {
        tokenRepository.deleteExpiredTokens();
    }
}