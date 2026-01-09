package ams_crypto.serveur.Controller;

import ams_crypto.serveur.Model.Entity.Notification;
import ams_crypto.serveur.Model.Service.NotificationService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.AuthorityUtils;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.util.Arrays;

import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.when;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.authentication;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(NotificationController.class)
public class NotificationControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private NotificationService notificationService;

    private Notification sampleNotification;
    private final Long testUserId = 1L;

    @BeforeEach
    void setUp() {
        sampleNotification = new Notification();
        sampleNotification.setIdNotification(500L);
        sampleNotification.setMessage("Prix Bitcoin supérieur à 50000");
        sampleNotification.setLue(false);
    }

    private UsernamePasswordAuthenticationToken mockAuth() {
        return new UsernamePasswordAuthenticationToken(
            testUserId, 
            null, 
            AuthorityUtils.createAuthorityList("ROLE_USER")
        );
    }

    @Test
    @DisplayName("GET /notifications - Récupérer toutes les notifications")
    void testGetNotifications() throws Exception {
        when(notificationService.getNotificationsByUserId(testUserId))
                .thenReturn(Arrays.asList(sampleNotification));

        mockMvc.perform(get("/notifications")
                .with(authentication(mockAuth())))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].idNotification").value(500L))
                .andExpect(jsonPath("$[0].message").value("Prix Bitcoin supérieur à 50000"));
    }

    @Test
    @DisplayName("GET /notifications/unread - Récupérer les non lues")
    void testGetUnreadNotifications() throws Exception {
        when(notificationService.getUnreadNotificationsByUserId(testUserId))
                .thenReturn(Arrays.asList(sampleNotification));

        mockMvc.perform(get("/notifications/unread")
                .with(authentication(mockAuth())))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(1));
    }

    @Test
    @DisplayName("GET /notifications/count - Compter les messages non lus")
    void testCountUnreadNotifications() throws Exception {
        when(notificationService.countUnreadNotifications(testUserId)).thenReturn(3L);

        mockMvc.perform(get("/notifications/count")
                .with(authentication(mockAuth())))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.count").value(3));
    }

    @Test
    @DisplayName("POST /notifications/read/{id} - Marquer comme lue")
    void testMarkAsRead_Success() throws Exception {
        sampleNotification.setLue(true);
        when(notificationService.markAsRead(eq(testUserId), eq(500L))).thenReturn(sampleNotification);

        mockMvc.perform(post("/notifications/read/500")
                        .with(authentication(mockAuth()))
                        .with(csrf()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.lue").value(true));
    }

    @Test
    @DisplayName("POST /notifications/read-all - Marquer tout comme lu")
    void testMarkAllAsRead() throws Exception {
        mockMvc.perform(post("/notifications/read-all")
                        .with(authentication(mockAuth()))
                        .with(csrf()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true));
    }

    @Test
    @DisplayName("DELETE /notifications/{id} - Supprimer une notification")
    void testDeleteNotification() throws Exception {
        mockMvc.perform(delete("/notifications/500")
                        .with(authentication(mockAuth()))
                        .with(csrf()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.message").value("Notification supprimée"));
    }

    @Test
    @DisplayName("DELETE /notifications/clear-read - Nettoyer les notifications lues")
    void testDeleteReadNotifications() throws Exception {
        mockMvc.perform(delete("/notifications/clear-read")
                        .with(authentication(mockAuth()))
                        .with(csrf()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true));
    }

    @Test
    @DisplayName("Error Handling - Retourner BadRequest si notification introuvable")
    void testMarkAsRead_NotFound() throws Exception {
        when(notificationService.markAsRead(eq(testUserId), anyLong())).thenReturn(null);

        mockMvc.perform(post("/notifications/read/999")
                        .with(authentication(mockAuth()))
                        .with(csrf()))
                .andExpect(status().isBadRequest())
                .andExpect(content().string("Notification non trouvée"));
    }
}