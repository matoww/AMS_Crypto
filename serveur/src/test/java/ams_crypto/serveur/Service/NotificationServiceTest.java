package ams_crypto.serveur.Service;

import ams_crypto.serveur.Model.Entity.Notification;
import ams_crypto.serveur.Model.Entity.Utilisateur;
import ams_crypto.serveur.Model.Repository.NotificationRepository;
import ams_crypto.serveur.Model.Service.NotificationService;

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
public class NotificationServiceTest {

    @Mock
    private NotificationRepository notificationRepository;

    @InjectMocks
    private NotificationService notificationService;

    private Utilisateur mockUser;
    private Notification mockNotification;
    private Long userId = 1L;
    private Long notificationId = 100L;

    @BeforeEach
    void setUp() {
        mockUser = new Utilisateur();
        mockUser.setId(userId);

        mockNotification = new Notification();
        mockNotification.setIdNotification(notificationId);
        mockNotification.setUtilisateur(mockUser);
        mockNotification.setLue(false);
    }

    @Test
    @DisplayName("Récupération - Liste complète par ID utilisateur")
    void testGetNotificationsByUserId() {
        when(notificationRepository.findByUtilisateurId(userId))
            .thenReturn(Arrays.asList(mockNotification));

        List<Notification> result = notificationService.getNotificationsByUserId(userId);

        assertEquals(1, result.size());
        verify(notificationRepository).findByUtilisateurId(userId);
    }

    @Test
    @DisplayName("Lecture - Marquer une notification comme lue avec succès")
    void testMarkAsRead_Success() {
        when(notificationRepository.findById(notificationId)).thenReturn(Optional.of(mockNotification));
        when(notificationRepository.save(any(Notification.class))).thenAnswer(i -> i.getArguments()[0]);

        Notification result = notificationService.markAsRead(userId, notificationId);

        assertNotNull(result);
        assertTrue(result.getLue());
        verify(notificationRepository).save(mockNotification);
    }

    @Test
    @DisplayName("Sécurité - Échec de lecture si la notification appartient à un autre")
    void testMarkAsRead_WrongUser() {
        Utilisateur otherUser = new Utilisateur();
        otherUser.setId(99L);
        mockNotification.setUtilisateur(otherUser);
        
        when(notificationRepository.findById(notificationId)).thenReturn(Optional.of(mockNotification));

        Notification result = notificationService.markAsRead(userId, notificationId);

        assertNull(result);
        verify(notificationRepository, never()).save(any());
    }

    @Test
    @DisplayName("Compte - Retourner le nombre de notifications non lues")
    void testCountUnreadNotifications() {
        when(notificationRepository.countUnreadByUtilisateurId(userId)).thenReturn(5L);

        Long count = notificationService.countUnreadNotifications(userId);

        assertEquals(5L, count);
    }

    @Test
    @DisplayName("Suppression - Supprimer uniquement les notifications lues")
    void testDeleteReadNotifications() {
        Notification readNotif = new Notification();
        readNotif.setLue(true);
        Notification unreadNotif = new Notification();
        unreadNotif.setLue(false);

        when(notificationRepository.findByUtilisateurId(userId))
            .thenReturn(Arrays.asList(readNotif, unreadNotif));

        notificationService.deleteReadNotifications(userId);

        verify(notificationRepository, times(1)).delete(readNotif);
        verify(notificationRepository, never()).delete(unreadNotif);
    }

    @Test
    @DisplayName("Suppression - Supprimer par ID d'alerte")
    void testDeleteByAlerteId() {
        notificationService.deleteByAlerteId(50L);

        verify(notificationRepository).deleteByAlerteId(50L);
    }
}