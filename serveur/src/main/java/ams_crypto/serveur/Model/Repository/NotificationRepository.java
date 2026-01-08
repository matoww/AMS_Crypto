package ams_crypto.serveur.Model.Repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import ams_crypto.serveur.Model.Entity.Notification;

@Repository
public interface NotificationRepository extends JpaRepository<Notification, Long> {
    
    // Récupérer toutes les notifications d'un utilisateur
    @Query("SELECT n FROM Notification n WHERE n.utilisateur.id = :userId ORDER BY n.dateCreation DESC")
    List<Notification> findByUtilisateurId(@Param("userId") Long userId);
    
    // Récupérer les notifications non lues d'un utilisateur
    @Query("SELECT n FROM Notification n WHERE n.utilisateur.id = :userId AND n.lue = false ORDER BY n.dateCreation DESC")
    List<Notification> findUnreadByUtilisateurId(@Param("userId") Long userId);
    
    // Compter les notifications non lues
    @Query("SELECT COUNT(n) FROM Notification n WHERE n.utilisateur.id = :userId AND n.lue = false")
    Long countUnreadByUtilisateurId(@Param("userId") Long userId);
    
    // Marquer toutes les notifications comme lues
    @Modifying
    @Query("UPDATE Notification n SET n.lue = true WHERE n.utilisateur.id = :userId AND n.lue = false")
    void markAllAsReadByUtilisateurId(@Param("userId") Long userId);
    
    // Récupérer les dernières notifications (limité)
    @Query("SELECT n FROM Notification n WHERE n.utilisateur.id = :userId ORDER BY n.dateCreation DESC LIMIT :limit")
    List<Notification> findRecentByUtilisateurId(@Param("userId") Long userId, @Param("limit") int limit);

    @Modifying
    @Query ("DELETE FROM Notification n WHERE n.alerte.id = :alerteId")
    void deleteByAlerteId(@Param("alerteId") Long alerteId);
}