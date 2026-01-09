package ams_crypto.serveur.Service;

import ams_crypto.serveur.Model.Entity.CryptoMonnaie;
import ams_crypto.serveur.Model.Entity.Favori;
import ams_crypto.serveur.Model.Entity.Utilisateur;
import ams_crypto.serveur.Model.Repository.CryptoMonnaieRepository;
import ams_crypto.serveur.Model.Repository.FavoriRepository;
import ams_crypto.serveur.Model.Repository.UtilisateurRepository;
import ams_crypto.serveur.Model.Service.FavoriService;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Arrays;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class FavoriServiceTest {

    @Mock
    private FavoriRepository favoriRepository;
    @Mock
    private UtilisateurRepository utilisateurRepository;
    @Mock
    private CryptoMonnaieRepository cryptoMonnaieRepository;

    @InjectMocks
    private FavoriService favoriService;

    private Utilisateur mockUser;
    private CryptoMonnaie mockCrypto;
    private Long userId = 1L;
    private String cryptoName = "Bitcoin";

    @BeforeEach
    void setUp() {
        mockUser = new Utilisateur();
        mockUser.setId(userId);

        mockCrypto = new CryptoMonnaie(cryptoName, "BTC");
        mockCrypto.setIdCrypto(10L);
    }

    @Test
    @DisplayName("Récupération - Liste des favoris par ID utilisateur")
    void testGetFavorisByUserId() {
        // Arrange
        when(favoriRepository.findByUtilisateurId(userId)).thenReturn(Arrays.asList(new Favori(mockUser, mockCrypto)));

        // Act
        List<Favori> result = favoriService.getFavorisByUserId(userId);

        // Assert
        assertEquals(1, result.size());
        verify(favoriRepository).findByUtilisateurId(userId);
    }

    @Test
    @DisplayName("Ajout - Succès de l'ajout en favori")
    void testAddFavori_Success() {
        // Arrange
        when(cryptoMonnaieRepository.findByName(cryptoName)).thenReturn(mockCrypto);
        when(favoriRepository.existsByUtilisateurIdAndCryptoId(userId, 10L)).thenReturn(false);
        when(utilisateurRepository.findById(userId)).thenReturn(Optional.of(mockUser));
        when(favoriRepository.save(any(Favori.class))).thenAnswer(i -> i.getArguments()[0]);

        // Act
        Favori result = favoriService.addFavori(userId, cryptoName);

        // Assert
        assertNotNull(result);
        assertEquals(mockUser, result.getUtilisateur());
        assertEquals(mockCrypto, result.getCryptoMonnaie());
        verify(favoriRepository).save(any(Favori.class));
    }

    @Test
    @DisplayName("Ajout - Échec si la crypto n'existe pas")
    void testAddFavori_CryptoNotFound() {
        // Arrange
        when(cryptoMonnaieRepository.findByName("Inconnue")).thenReturn(null);

        // Act & Assert
        assertThrows(IllegalArgumentException.class, () -> favoriService.addFavori(userId, "Inconnue"));
    }

    @Test
    @DisplayName("Suppression - Succès du retrait des favoris")
    void testRemoveFavori_Success() {
        // Arrange
        Favori existingFavori = new Favori(mockUser, mockCrypto);
        when(cryptoMonnaieRepository.findByName(cryptoName)).thenReturn(mockCrypto);
        when(favoriRepository.findByUtilisateurIdAndCryptoId(userId, 10L)).thenReturn(existingFavori);

        // Act
        favoriService.removeFavori(userId, cryptoName);

        // Assert
        verify(favoriRepository).delete(existingFavori);
    }

    @Test
    @DisplayName("Vérification - Statut favori positif")
    void testIsFavori_True() {
        // Arrange
        when(cryptoMonnaieRepository.findByName(cryptoName)).thenReturn(mockCrypto);
        when(favoriRepository.existsByUtilisateurIdAndCryptoId(userId, 10L)).thenReturn(true);

        // Act
        boolean result = favoriService.isFavori(userId, cryptoName);

        // Assert
        assertTrue(result);
    }

    @Test
    @DisplayName("Toggle - Ajout si absent")
    void testToggleFavori_AddsWhenAbsent() {
        // Arrange
        when(cryptoMonnaieRepository.findByName(cryptoName)).thenReturn(mockCrypto);
        when(favoriRepository.findByUtilisateurIdAndCryptoId(userId, 10L)).thenReturn(null);
        when(utilisateurRepository.findById(userId)).thenReturn(Optional.of(mockUser));

        // Act
        boolean isNowFavori = favoriService.toggleFavori(userId, cryptoName);

        // Assert
        assertTrue(isNowFavori);
        verify(favoriRepository).save(any(Favori.class));
    }

    @Test
    @DisplayName("Toggle - Suppression si présent")
    void testToggleFavori_RemovesWhenPresent() {
        // Arrange
        Favori existingFavori = new Favori(mockUser, mockCrypto);
        when(cryptoMonnaieRepository.findByName(cryptoName)).thenReturn(mockCrypto);
        when(favoriRepository.findByUtilisateurIdAndCryptoId(userId, 10L)).thenReturn(existingFavori);

        // Act
        boolean isNowFavori = favoriService.toggleFavori(userId, cryptoName);

        // Assert
        assertFalse(isNowFavori);
        verify(favoriRepository).delete(existingFavori);
    }
}