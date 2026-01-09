package ams_crypto.serveur.Service;

import ams_crypto.serveur.Model.DTO.ActifByPortefeuille;
import ams_crypto.serveur.Model.Entity.Actif;
import ams_crypto.serveur.Model.Entity.CryptoMonnaie;
import ams_crypto.serveur.Model.Repository.ActifRepository;
import ams_crypto.serveur.Model.Repository.TransactionRepository;
import ams_crypto.serveur.Model.Service.ActifService;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Arrays;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class ActifServiceTest {

    @Mock
    private ActifRepository actifRepository;

    @Mock
    private TransactionRepository transactionRepository;

    @InjectMocks
    private ActifService actifService;

    private CryptoMonnaie bitcoin;
    private Long idPortefeuille = 1L;

    @BeforeEach
    void setUp() {
        bitcoin = new CryptoMonnaie("Bitcoin", "BTC");
        bitcoin.setIdCrypto(10L);
    }

    @Test
    @DisplayName("Vérifier la récupération d'un actif spécifique par portefeuille et crypto")
    void testGetActifByPortefeuilleAndCrypto() {
        // Arrange
        Actif expectedActif = new Actif();
        when(actifRepository.getActifByPortefeuilleAndCrypto(idPortefeuille, 10L))
            .thenReturn(expectedActif);

        // Act
        Actif result = actifService.getActifByPortefeuilleAndCrypto(10L, idPortefeuille);

        // Assert
        assertNotNull(result);
        verify(actifRepository).getActifByPortefeuilleAndCrypto(idPortefeuille, 10L);
    }

    @Test
    @DisplayName("Calculer les actifs du portefeuille avec transformation DTO et prix moyen")
    void testGetActifByPortefeuilleMapping() {
        ActifByPortefeuille mockActif = mock(ActifByPortefeuille.class);
        when(mockActif.getCryptoMonnaie()).thenReturn(bitcoin);
        when(mockActif.getNombre()).thenReturn(2L);

        when(actifRepository.getActifByPortefeuille(idPortefeuille))
            .thenReturn(Arrays.asList(mockActif));

        when(transactionRepository.calculateAverageBuyPrice(idPortefeuille, 10L))
            .thenReturn(45000.0);

        // Act
        List<ams_crypto.serveur.Model.DTO.Actif> result = actifService.getActifByPortefeuille(idPortefeuille);

        // Assert
        assertEquals(1, result.size());
        ams_crypto.serveur.Model.DTO.Actif dto = result.get(0);
        
        assertEquals(bitcoin, dto.getCryptoMonnaie());
        assertEquals(2L, dto.getQuantite());
        assertEquals(45000.0, dto.getPrixAchatMoyen()); 
    }

    @Test
    @DisplayName("Gérer le cas où le prix d'achat moyen est null")
    void testGetActifByPortefeuilleWithNullPrice() {
        // Arrange
        ActifByPortefeuille mockActif = mock(ActifByPortefeuille.class);
        when(mockActif.getCryptoMonnaie()).thenReturn(bitcoin);
        when(mockActif.getNombre()).thenReturn(1L);

        when(actifRepository.getActifByPortefeuille(idPortefeuille))
            .thenReturn(Arrays.asList(mockActif));

        // Simulation d'un prix d'achat moyen non trouvable (null)
        when(transactionRepository.calculateAverageBuyPrice(idPortefeuille, 10L))
            .thenReturn(null);

        // Act
        List<ams_crypto.serveur.Model.DTO.Actif> result = actifService.getActifByPortefeuille(idPortefeuille);

        // Assert
        assertEquals(0.0, result.get(0).getPrixAchatMoyen()); // Doit retourner 0.0 par défaut
    }
}