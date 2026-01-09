package ams_crypto.serveur.Controller;

import java.util.List;
import java.util.Map;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RestController;

import ams_crypto.serveur.Model.Entity.Notification;
import ams_crypto.serveur.Model.Service.NotificationService;

@RestController
public class NotificationController {
    
    private final NotificationService notificationService;

    public NotificationController(NotificationService notificationService) {
        this.notificationService = notificationService;
    }
    
    /**
     * Récupère toutes les notifications de l'utilisateur
     * GET /notifications
     */
    @GetMapping("/notifications")
    public ResponseEntity<?> getNotifications(@AuthenticationPrincipal Long userId) {
        try {
            List<Notification> notifications = notificationService.getNotificationsByUserId(userId);
            return ResponseEntity.ok(notifications);
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(e.getMessage());
        }
    }
    
    /**
     * Récupère les notifications non lues
     * GET /notifications/unread
     */
    @GetMapping("/notifications/unread")
    public ResponseEntity<?> getUnreadNotifications(@AuthenticationPrincipal Long userId) {
        try {
            List<Notification> notifications = notificationService.getUnreadNotificationsByUserId(userId);
            return ResponseEntity.ok(notifications);
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(e.getMessage());
        }
    }
    
    /**
     * Compte les notifications non lues
     * GET /notifications/count
     */
    @GetMapping("/notifications/count")
    public ResponseEntity<?> countUnreadNotifications(@AuthenticationPrincipal Long userId) {
        try {
            Long count = notificationService.countUnreadNotifications(userId);
            return ResponseEntity.ok(Map.of("count", count));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(e.getMessage());
        }
    }
    
    /**
     * Marque une notification comme lue
     * POST /notifications/read/{notificationId}
     */
    @PostMapping("/notifications/read/{notificationId}")
    public ResponseEntity<?> markAsRead(
            @AuthenticationPrincipal Long userId,
            @PathVariable Long notificationId) {
        try {
            Notification notification = notificationService.markAsRead(userId, notificationId);
            if (notification != null) {
                return ResponseEntity.ok(notification);
            }
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body("Notification non trouvée");
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(e.getMessage());
        }
    }
    
    /**
     * Marque toutes les notifications comme lues
     * POST /notifications/read-all
     */
    @PostMapping("/notifications/read-all")
    public ResponseEntity<?> markAllAsRead(@AuthenticationPrincipal Long userId) {
        try {
            notificationService.markAllAsRead(userId);
            return ResponseEntity.ok(Map.of("success", true, "message", "Toutes les notifications marquées comme lues"));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(e.getMessage());
        }
    }
    
    /**
     * Supprime une notification
     * DELETE /notifications/{notificationId}
     */
    @DeleteMapping("/notifications/{notificationId}")
    public ResponseEntity<?> deleteNotification(
            @AuthenticationPrincipal Long userId,
            @PathVariable Long notificationId) {
        try {
            notificationService.deleteNotification(userId, notificationId);
            return ResponseEntity.ok(Map.of("success", true, "message", "Notification supprimée"));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(e.getMessage());
        }
    }
    
    /**
     * Supprime toutes les notifications lues
     * DELETE /notifications/clear-read
     */
    @DeleteMapping("/notifications/clear-read")
    public ResponseEntity<?> deleteReadNotifications(@AuthenticationPrincipal Long userId) {
        try {
            notificationService.deleteReadNotifications(userId);
            return ResponseEntity.ok(Map.of("success", true, "message", "Notifications lues supprimées"));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(e.getMessage());
        }
    }
}