package ams_crypto.serveur.Service;

import ams_crypto.serveur.Model.Entity.*;
import ams_crypto.serveur.Model.Repository.*;
import ams_crypto.serveur.Model.Service.AlerteService;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Locale;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class AlerteServiceTest {

    @Mock private AlerteRepository alerteRepository;
    @Mock private NotificationRepository notificationRepository;
    @Mock private UtilisateurRepository utilisateurRepository;
    @Mock private CryptoMonnaieRepository cryptoMonnaieRepository;

    @InjectMocks
    private AlerteService alerteService;

    private Utilisateur mockUser;
    private CryptoMonnaie mockCrypto;
    private Alerte mockAlerte;

    @BeforeEach
    void setUp() {
        Locale.setDefault(Locale.FRANCE);
        mockUser = new Utilisateur();
        mockUser.setId(1L);
        mockUser.setNomUtilisateur("TestUser");

        mockCrypto = new CryptoMonnaie("Bitcoin", "BTC");
        mockCrypto.setIdCrypto(100L);

        mockAlerte = new Alerte(mockUser, mockCrypto, Alerte.TypeCondition.SUPERIEUR, 
                                Alerte.TypeMetrique.PRIX, 50000.0, null, null);
        mockAlerte.setIdAlerte(1L);
        mockAlerte.setActive(true);
        mockAlerte.setDeclenchee(false);
    }

    @Test
    @DisplayName("Création - Succès avec validation utilisateur et crypto")
    void testCreateAlerte_Success() {
        when(utilisateurRepository.findById(1L)).thenReturn(Optional.of(mockUser));
        when(cryptoMonnaieRepository.findByName("Bitcoin")).thenReturn(mockCrypto);
        when(alerteRepository.save(any(Alerte.class))).thenAnswer(i -> i.getArguments()[0]);

        Alerte result = alerteService.createAlerte(1L, "Bitcoin", "SUPERIEUR", "PRIX", 50000.0, null, "Alerte !");

        assertNotNull(result);
        assertEquals(Alerte.TypeMetrique.PRIX, result.getTypeMetrique());
        verify(utilisateurRepository).findById(1L);
        verify(cryptoMonnaieRepository).findByName("Bitcoin");
    }

    @Test
    @DisplayName("Suppression - Supprime l'alerte et ses notifications associées")
    void testDeleteAlerte_Success() {
        when(alerteRepository.findById(1L)).thenReturn(Optional.of(mockAlerte));

        alerteService.deleteAlerte(1L, 1L);

        verify(notificationRepository).deleteByAlerteId(1L);
        verify(alerteRepository).delete(mockAlerte);
    }

    @Test
    @DisplayName("Toggle - Réinitialise l'état si l'alerte est réactivée")
    void testToggleAlerte_ResetOnReactivation() {
        mockAlerte.setActive(true);
        mockAlerte.setDeclenchee(true);
        when(alerteRepository.findById(1L)).thenReturn(Optional.of(mockAlerte));
        when(alerteRepository.save(any(Alerte.class))).thenAnswer(i -> i.getArguments()[0]);

        Alerte disabled = alerteService.toggleAlerte(1L, 1L);
        assertFalse(disabled.getActive());

        Alerte reactivated = alerteService.toggleAlerte(1L, 1L);
        assertTrue(reactivated.getActive());
        assertFalse(reactivated.getDeclenchee());
    }

    @Test
    @DisplayName("Moteur - Déclenchement sur franchissement de prix supérieur")
    void testCheckAndTriggerAlertes_PriceTrigger() {
        when(alerteRepository.findActiveByCryptoName("Bitcoin")).thenReturn(List.of(mockAlerte));
        when(notificationRepository.save(any(Notification.class))).thenAnswer(i -> i.getArguments()[0]);

        List<Notification> notifications = alerteService.checkAndTriggerAlertes("Bitcoin", 60000f, 1000f, 5f);

        assertEquals(1, notifications.size());
        assertTrue(mockAlerte.getDeclenchee());
        assertNotNull(mockAlerte.getDateDeclenchement());
        assertTrue(notifications.get(0).getMessage().contains("dépassé 50000,00"));
    }

    @Test
    @DisplayName("Moteur - Déclenchement sur variation en pourcentage (Baisse)")
    void testCheckAndTriggerAlertes_VariationBaisse() {
        Alerte varAlerte = new Alerte(mockUser, mockCrypto, Alerte.TypeCondition.VARIATION_BAISSE, 
                                      Alerte.TypeMetrique.PRIX, 10.0, 1000.0, null);
        varAlerte.setActive(true);

        when(alerteRepository.findActiveByCryptoName("Bitcoin")).thenReturn(List.of(varAlerte));
        when(notificationRepository.save(any(Notification.class))).thenAnswer(i -> i.getArguments()[0]);

        List<Notification> notifications = alerteService.checkAndTriggerAlertes("Bitcoin", 850f, 1000f, -15f);

        assertEquals(1, notifications.size());
        assertTrue(varAlerte.getDeclenchee());
        System.out.println(notifications.get(0).getMessage());
        assertTrue(notifications.get(0).getMessage().contains("baissé de 15,00%"));
    }

    @Test
    @DisplayName("Moteur - Pas de déclenchement si le seuil n'est pas atteint")
    void testCheckAndTriggerAlertes_NoTrigger() {
        mockAlerte.setSeuilValeur(100000.0); 
        when(alerteRepository.findActiveByCryptoName("Bitcoin")).thenReturn(List.of(mockAlerte));

        List<Notification> notifications = alerteService.checkAndTriggerAlertes("Bitcoin", 60000f, 1000f, 5f);

        assertTrue(notifications.isEmpty());
        assertFalse(mockAlerte.getDeclenchee());
    }

    @Test
    @DisplayName("Message - Utilise le message personnalisé si défini")
    void testBuildNotificationMessage_CustomMessage() {
        mockAlerte.setMessagePersonnalise("Attention ! Vends tout !");
        when(alerteRepository.findActiveByCryptoName("Bitcoin")).thenReturn(List.of(mockAlerte));
        when(notificationRepository.save(any(Notification.class))).thenAnswer(i -> i.getArguments()[0]);

        List<Notification> notifications = alerteService.checkAndTriggerAlertes("Bitcoin", 60000f, 1000f, 5f);

        assertEquals("Attention ! Vends tout !", notifications.get(0).getMessage()); 
    }
}