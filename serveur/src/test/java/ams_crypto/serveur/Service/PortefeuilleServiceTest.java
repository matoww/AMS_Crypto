package ams_crypto.serveur.Service;

import ams_crypto.serveur.Model.Entity.Portefeuille;
import ams_crypto.serveur.Model.Repository.PortefeuilleRepository;
import ams_crypto.serveur.Model.Service.PortefeuilleService;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class PortefeuilleServiceTest {

    @Mock
    private PortefeuilleRepository portefeuilleRepository;

    @InjectMocks
    private PortefeuilleService portefeuilleService;

    @Test
    @DisplayName("Récupération - Trouver le portefeuille d'un utilisateur par son ID")
    void testGetPortefeuilleByIdUtilisateur_Success() {
        // Arrange : Préparer un portefeuille fictif
        Long userId = 1L;
        Portefeuille mockPortefeuille = new Portefeuille();
        mockPortefeuille.setIdPortefeuille(10L);
        mockPortefeuille.setSolde(5000.0d); // Solde de 5000$

        when(portefeuilleRepository.getPortefeuilleByIdUtilisateur(userId)).thenReturn(mockPortefeuille);

        // Act : Appeler la méthode du service
        Portefeuille result = portefeuilleService.getPortefeuilleByIdUtilisateur(userId);

        // Assert
        assertNotNull(result);
        assertEquals(10L, result.getIdPortefeuille());
        assertEquals(5000.0d, result.getSolde());
        
        // Vérifier que le repository a été sollicité avec le bon ID utilisateur
        verify(portefeuilleRepository).getPortefeuilleByIdUtilisateur(userId);
    }

    @Test
    @DisplayName("Récupération - Retourner null si aucun portefeuille n'est trouvé")
    void testGetPortefeuilleByIdUtilisateur_NotFound() {
        // Arrange
        Long userId = 99L;
        when(portefeuilleRepository.getPortefeuilleByIdUtilisateur(userId)).thenReturn(null);

        // Act
        Portefeuille result = portefeuilleService.getPortefeuilleByIdUtilisateur(userId);

        // Assert
        assertNull(result);
        verify(portefeuilleRepository).getPortefeuilleByIdUtilisateur(userId);
    }
}