package ams_crypto.serveur.Service;

import ams_crypto.serveur.Model.Entity.PasswordResetToken;
import ams_crypto.serveur.Model.Entity.Utilisateur;
import ams_crypto.serveur.Model.Repository.PasswordResetTokenRepository;
import ams_crypto.serveur.Model.Repository.UtilisateurRepository;
import ams_crypto.serveur.Model.Service.EmailService;
import ams_crypto.serveur.Model.Service.PasswordResetTokenService;
import jakarta.mail.MessagingException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class PasswordResetTokenServiceTest {

    @Mock private PasswordResetTokenRepository tokenRepository;
    @Mock private UtilisateurRepository utilisateurRepository;
    @Mock private EmailService emailService;
    @Mock private PasswordEncoder passwordEncoder;

    @InjectMocks
    private PasswordResetTokenService passwordResetService;

    private Utilisateur mockUser;
    private String testEmail = "user@test.com";

    @BeforeEach
    void setUp() {
        mockUser = new Utilisateur();
        mockUser.setId(1L);
        mockUser.setEmail(testEmail);
        mockUser.setNomUtilisateur("TestUser");
    }

    @Test
    @DisplayName("Initiation - Retourne true même si l'utilisateur n'existe pas (Sécurité)")
    void testInitiatePasswordReset_UserNotFound() throws MessagingException {
        when(utilisateurRepository.findByEmail(testEmail)).thenReturn(null);

        boolean result = passwordResetService.initiatePasswordReset(testEmail);

        assertTrue(result);
        verify(tokenRepository, never()).save(any());
        verify(emailService, never()).sendPasswordResetEmail(anyString(), anyString(), anyString());
    }

    @Test
    @DisplayName("Initiation - Succès : Nettoie les anciens tokens et envoie l'email")
    void testInitiatePasswordReset_Success() throws MessagingException {
        when(utilisateurRepository.findByEmail(testEmail)).thenReturn(mockUser);

        boolean result = passwordResetService.initiatePasswordReset(testEmail);

        assertTrue(result);
        verify(tokenRepository).deleteByUtilisateurId(mockUser.getId());
        verify(tokenRepository).save(any(PasswordResetToken.class));
        verify(emailService).sendPasswordResetEmail(eq(testEmail), anyString(), eq("TestUser"));
    }

    @Test
    @DisplayName("Validation - Vérifie l'état de validité d'un token existant")
    void testValidateToken_Success() {
        PasswordResetToken mockToken = mock(PasswordResetToken.class);
        when(mockToken.isValid()).thenReturn(true);
        when(tokenRepository.findByToken("valid-token")).thenReturn(Optional.of(mockToken));

        boolean isValid = passwordResetService.validateToken("valid-token");

        assertTrue(isValid);
    }

    @Test
    @DisplayName("Réinitialisation - Met à jour le mot de passe et marque le token comme utilisé")
    void testResetPassword_Success() {
        PasswordResetToken resetToken = new PasswordResetToken("valid-token", mockUser);
        resetToken.setUtilise(false);
        
        when(tokenRepository.findByToken("valid-token")).thenReturn(Optional.of(resetToken));
        when(passwordEncoder.encode("newPassword123")).thenReturn("encodedPassword");

        boolean result = passwordResetService.resetPassword("valid-token", "newPassword123");

        assertTrue(result);
        assertEquals("encodedPassword", mockUser.getMotDePasse());
        assertTrue(resetToken.getUtilise());
        verify(utilisateurRepository).save(mockUser);
        verify(tokenRepository).save(resetToken);
    }

    @Test
    @DisplayName("Réinitialisation - Échec si le token est invalide ou null")
    void testResetPassword_InvalidToken() {
        when(tokenRepository.findByToken("invalid-token")).thenReturn(Optional.empty());

        boolean result = passwordResetService.resetPassword("invalid-token", "password");

        assertFalse(result);
        verify(utilisateurRepository, never()).save(any());
    }

    @Test
    @DisplayName("Nettoyage - Appelle la suppression des tokens expirés")
    void testCleanupExpiredTokens() {
        passwordResetService.cleanupExpiredTokens();

        verify(tokenRepository).deleteExpiredTokens();
    }
}