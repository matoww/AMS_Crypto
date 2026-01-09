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
        Long userId = 1L;
        Portefeuille mockPortefeuille = new Portefeuille();
        mockPortefeuille.setIdPortefeuille(10L);
        mockPortefeuille.setSolde(5000.0d);

        when(portefeuilleRepository.getPortefeuilleByIdUtilisateur(userId)).thenReturn(mockPortefeuille);

        Portefeuille result = portefeuilleService.getPortefeuilleByIdUtilisateur(userId);

        assertNotNull(result);
        assertEquals(10L, result.getIdPortefeuille());
        assertEquals(5000.0d, result.getSolde());
        
        verify(portefeuilleRepository).getPortefeuilleByIdUtilisateur(userId);
    }

    @Test
    @DisplayName("Récupération - Retourner null si aucun portefeuille n'est trouvé")
    void testGetPortefeuilleByIdUtilisateur_NotFound() {
        Long userId = 99L;
        when(portefeuilleRepository.getPortefeuilleByIdUtilisateur(userId)).thenReturn(null);

        Portefeuille result = portefeuilleService.getPortefeuilleByIdUtilisateur(userId);

        assertNull(result);
        verify(portefeuilleRepository).getPortefeuilleByIdUtilisateur(userId);
    }
}