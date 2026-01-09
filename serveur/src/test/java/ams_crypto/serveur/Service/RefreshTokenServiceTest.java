package ams_crypto.serveur.Service;

import ams_crypto.serveur.Model.Entity.RefreshToken;
import ams_crypto.serveur.Model.Entity.Utilisateur;
import ams_crypto.serveur.Model.Repository.RefreshTokenRepository;
import ams_crypto.serveur.Model.Repository.UtilisateurRepository;
import ams_crypto.serveur.Model.Service.RefreshTokenService;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.test.util.ReflectionTestUtils;

import java.time.Instant;
import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class RefreshTokenServiceTest {

    @Mock
    private RefreshTokenRepository refreshTokenRepository;

    @Mock
    private UtilisateurRepository utilisateurRepository;

    @InjectMocks
    private RefreshTokenService refreshTokenService;

    private Utilisateur mockUser;
    private Long userId = 1L;
    private String tokenStr = UUID.randomUUID().toString();

    @BeforeEach
    void setUp() {
        ReflectionTestUtils.setField(refreshTokenService, "refreshTokenDurationMs", 3600000L);

        mockUser = new Utilisateur();
        mockUser.setId(userId);
        mockUser.setNomUtilisateur("TestUser");
    }

    @Test
    @DisplayName("Recherche - Trouver un token par sa chaîne de caractères")
    void testFindByToken() {
        RefreshToken token = new RefreshToken();
        token.setToken(tokenStr);
        when(refreshTokenRepository.findByToken(tokenStr)).thenReturn(Optional.of(token));

        Optional<RefreshToken> result = refreshTokenService.findByToken(tokenStr);

        assertTrue(result.isPresent());
        assertEquals(tokenStr, result.get().getToken());
    }

    @Test
    @DisplayName("Création - Générer un nouveau refresh token et nettoyer les anciens")
    void testCreateRefreshToken() {
        when(utilisateurRepository.findById(userId)).thenReturn(Optional.of(mockUser));
        when(refreshTokenRepository.save(any(RefreshToken.class))).thenAnswer(i -> i.getArguments()[0]);

        RefreshToken result = refreshTokenService.createRefreshToken(userId);

        assertNotNull(result);
        assertEquals(mockUser, result.getUtilisateur());
        assertNotNull(result.getToken());
        assertTrue(result.getExpiryDate().isAfter(Instant.now()));
        
        verify(refreshTokenRepository).deleteByUtilisateur(mockUser);
        verify(refreshTokenRepository).save(any(RefreshToken.class));
    }

    @Test
    @DisplayName("Expiration - Retourner le token s'il est encore valide")
    void testVerifyExpiration_Valid() {
        RefreshToken token = new RefreshToken();
        token.setExpiryDate(Instant.now().plusSeconds(100));

        RefreshToken result = refreshTokenService.verifyExpiration(token);

        assertEquals(token, result);
        verify(refreshTokenRepository, never()).delete(any());
    }

    @Test
    @DisplayName("Expiration - Lever une exception et supprimer le token s'il est expiré")
    void testVerifyExpiration_Expired() {
        RefreshToken token = new RefreshToken();
        token.setExpiryDate(Instant.now().minusSeconds(100));

        RuntimeException exception = assertThrows(RuntimeException.class, () -> {
            refreshTokenService.verifyExpiration(token);
        });

        assertTrue(exception.getMessage().contains("expiré"));
        verify(refreshTokenRepository).delete(token);
    }

    @Test
    @DisplayName("Recherche par User - Trouver le token associé à un utilisateur")
    void testFindByUserId() {
        RefreshToken token = new RefreshToken();
        when(refreshTokenRepository.findByUtilisateurId(userId)).thenReturn(Optional.of(token));

        Optional<RefreshToken> result = refreshTokenService.findByUserId(userId);

        assertTrue(result.isPresent());
        verify(refreshTokenRepository).findByUtilisateurId(userId);
    }
}
