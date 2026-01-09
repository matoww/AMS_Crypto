package ams_crypto.serveur.Model.Service;

import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import ams_crypto.serveur.Model.Entity.Notification;
import ams_crypto.serveur.Model.Repository.NotificationRepository;

@Service
public class NotificationService {
    
    private final NotificationRepository notificationRepository;

    public NotificationService(NotificationRepository notificationRepository) {
        this.notificationRepository = notificationRepository;
    }
    
    /**
     * Récupère toutes les notifications d'un utilisateur
     */
    public List<Notification> getNotificationsByUserId(Long userId) {
        return notificationRepository.findByUtilisateurId(userId);
    }
    
    /**
     * Récupère les notifications non lues d'un utilisateur
     */
    public List<Notification> getUnreadNotificationsByUserId(Long userId) {
        return notificationRepository.findUnreadByUtilisateurId(userId);
    }
    
    /**
     * Compte les notifications non lues
     */
    public Long countUnreadNotifications(Long userId) {
        return notificationRepository.countUnreadByUtilisateurId(userId);
    }
    
    /**
     * Marque une notification comme lue
     */
    @Transactional
    public Notification markAsRead(Long userId, Long notificationId) {
        Notification notification = notificationRepository.findById(notificationId).orElse(null);
        if (notification != null && notification.getUtilisateur().getId().equals(userId)) {
            notification.setLue(true);
            return notificationRepository.save(notification);
        }
        return null;
    }
    
    /**
     * Marque toutes les notifications comme lues
     */
    @Transactional
    public void markAllAsRead(Long userId) {
        notificationRepository.markAllAsReadByUtilisateurId(userId);
    }
    
    /**
     * Supprime une notification
     */
    @Transactional
    public void deleteNotification(Long userId, Long notificationId) {
        Notification notification = notificationRepository.findById(notificationId).orElse(null);
        if (notification != null && notification.getUtilisateur().getId().equals(userId)) {
            notificationRepository.delete(notification);
        }
    }
    
    /**
     * Supprime toutes les notifications lues d'un utilisateur
     */
    @Transactional
    public void deleteReadNotifications(Long userId) {
        List<Notification> notifications = notificationRepository.findByUtilisateurId(userId);
        for (Notification n : notifications) {
            if (n.getLue()) {
                notificationRepository.delete(n);
            }
        }
    }

    /**
     * Supprime les notifications associées à une alerte
     */
    @Transactional
    public void deleteByAlerteId(Long alerteId) {
        notificationRepository.deleteByAlerteId(alerteId);
    }
}