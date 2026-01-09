package ams_crypto.serveur.Model.Service;

import java.sql.Timestamp;
import java.util.ArrayList;
import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import ams_crypto.serveur.Model.Entity.Alerte;
import ams_crypto.serveur.Model.Entity.Alerte.TypeCondition;
import ams_crypto.serveur.Model.Entity.Alerte.TypeMetrique;
import ams_crypto.serveur.Model.Entity.CryptoMonnaie;
import ams_crypto.serveur.Model.Entity.Notification;
import ams_crypto.serveur.Model.Entity.Utilisateur;
import ams_crypto.serveur.Model.Repository.AlerteRepository;
import ams_crypto.serveur.Model.Repository.CryptoMonnaieRepository;
import ams_crypto.serveur.Model.Repository.NotificationRepository;
import ams_crypto.serveur.Model.Repository.UtilisateurRepository;

@Service
public class AlerteService {
    
    private final AlerteRepository alerteRepository;
    private final NotificationRepository notificationRepository;
    private final UtilisateurRepository utilisateurRepository;
    private final CryptoMonnaieRepository cryptoMonnaieRepository;

    public AlerteService(AlerteRepository alerteRepository, NotificationRepository notificationRepository,
                         UtilisateurRepository utilisateurRepository, CryptoMonnaieRepository cryptoMonnaieRepository) {
        this.alerteRepository = alerteRepository;
        this.notificationRepository = notificationRepository;
        this.utilisateurRepository = utilisateurRepository;
        this.cryptoMonnaieRepository = cryptoMonnaieRepository;
    }
    
    /**
     * Récupère toutes les alertes d'un utilisateur
     */
    public List<Alerte> getAlertesByUserId(Long userId) {
        return alerteRepository.findByUtilisateurId(userId);
    }
    
    /**
     * Récupère les alertes actives d'un utilisateur
     */
    public List<Alerte> getActiveAlertesByUserId(Long userId) {
        return alerteRepository.findActiveByUtilisateurId(userId);
    }
    
    /**
     * Récupère les alertes d'un utilisateur pour une crypto
     */
    public List<Alerte> getAlertesByUserIdAndCrypto(Long userId, String cryptoName) {
        return alerteRepository.findByUtilisateurIdAndCryptoName(userId, cryptoName);
    }
    
    /**
     * Crée une nouvelle alerte
     */
    public Alerte createAlerte(Long userId, String cryptoName, String typeCondition, 
                                String typeMetrique, Double seuilValeur, Double valeurReference,
                                String messagePersonnalise) {
        
        Utilisateur user = utilisateurRepository.findById(userId).orElse(null);
        if (user == null) {
            throw new IllegalArgumentException("Utilisateur non trouvé");
        }
        
        CryptoMonnaie crypto = cryptoMonnaieRepository.findByName(cryptoName);
        if (crypto == null) {
            throw new IllegalArgumentException("Crypto non trouvée: " + cryptoName);
        }
        
        TypeCondition condition = TypeCondition.valueOf(typeCondition);
        TypeMetrique metrique = TypeMetrique.valueOf(typeMetrique);
        
        Alerte alerte = new Alerte(user, crypto, condition, metrique, seuilValeur, valeurReference, messagePersonnalise);
        return alerteRepository.save(alerte);
    }
    
    /**
     * Supprime une alerte
     */
    @Transactional
    public void deleteAlerte(Long userId, Long alerteId) {
        Alerte alerte = alerteRepository.findById(alerteId).orElse(null);
        if (alerte != null && alerte.getUtilisateur().getId().equals(userId)) {
            notificationRepository.deleteByAlerteId(alerteId);
            alerteRepository.delete(alerte);
        }
    }
    
    /**
     * Active/Désactive une alerte
     */
    @Transactional
    public Alerte toggleAlerte(Long userId, Long alerteId) {
        Alerte alerte = alerteRepository.findById(alerteId).orElse(null);
        if (alerte != null && alerte.getUtilisateur().getId().equals(userId)) {
            alerte.setActive(!alerte.getActive());
            // Si on réactive une alerte déclenchée, la remettre en non-déclenchée
            if (alerte.getActive() && alerte.getDeclenchee()) {
                alerte.setDeclenchee(false);
                alerte.setDateDeclenchement(null);
            }
            return alerteRepository.save(alerte);
        }
        return null;
    }
    
    /**
     * Vérifie et déclenche les alertes pour une crypto donnée
     * Cette méthode est appelée quand de nouvelles données crypto arrivent
     */
    @Transactional
    public List<Notification> checkAndTriggerAlertes(String cryptoName, float prixUSD, float volumeEchange, float variation) {
        List<Alerte> alertes = alerteRepository.findActiveByCryptoName(cryptoName);
        List<Notification> notifications = new ArrayList<>();
        
        for (Alerte alerte : alertes) {
            boolean shouldTrigger = false;
            double currentValue = 0;
            String metriqueLabel = "";
            
            // Déterminer la valeur actuelle selon la métrique
            switch (alerte.getTypeMetrique()) {
                case PRIX:
                    currentValue = prixUSD;
                    metriqueLabel = "prix";
                    break;
                case VOLUME:
                    currentValue = volumeEchange;
                    metriqueLabel = "volume";
                    break;
                case VARIATION:
                    currentValue = variation;
                    metriqueLabel = "variation";
                    break;
            }
            
            // Vérifier la condition
            switch (alerte.getTypeCondition()) {
                case SUPERIEUR:
                    shouldTrigger = currentValue > alerte.getSeuilValeur();
                    break;
                case INFERIEUR:
                    shouldTrigger = currentValue < alerte.getSeuilValeur();
                    break;
                case VARIATION_HAUSSE:
                    if (alerte.getValeurReference() != null && alerte.getValeurReference() > 0) {
                        double variationPercent = ((currentValue - alerte.getValeurReference()) / alerte.getValeurReference()) * 100;
                        shouldTrigger = variationPercent >= alerte.getSeuilValeur();
                    }
                    break;
                case VARIATION_BAISSE:
                    if (alerte.getValeurReference() != null && alerte.getValeurReference() > 0) {
                        double variationPercent = ((currentValue - alerte.getValeurReference()) / alerte.getValeurReference()) * 100;
                        shouldTrigger = variationPercent <= -alerte.getSeuilValeur();
                    }
                    break;
            }
            
            if (shouldTrigger) {
                // Marquer l'alerte comme déclenchée
                alerte.setDeclenchee(true);
                alerte.setDateDeclenchement(new Timestamp(System.currentTimeMillis()));
                alerteRepository.save(alerte);
                
                // Créer la notification
                String message = buildNotificationMessage(alerte, cryptoName, currentValue, metriqueLabel);
                Notification notification = new Notification(
                    alerte.getUtilisateur(),
                    alerte,
                    message,
                    currentValue
                );
                notifications.add(notificationRepository.save(notification));
            }
        }
        
        return notifications;
    }
    
    /**
     * Construit le message de notification
     */
    private String buildNotificationMessage(Alerte alerte, String cryptoName, double currentValue, String metriqueLabel) {
        if (alerte.getMessagePersonnalise() != null && !alerte.getMessagePersonnalise().isEmpty()) {
            return alerte.getMessagePersonnalise();
        }
        
        String symbol = alerte.getCryptoMonnaie().getSymbole();
        String conditionText = "";
        
        switch (alerte.getTypeCondition()) {
            case SUPERIEUR:
                conditionText = String.format("Le %s de %s (%s) a dépassé %.2f (actuellement: %.2f)", 
                    metriqueLabel, cryptoName, symbol, alerte.getSeuilValeur(), currentValue);
                break;
            case INFERIEUR:
                conditionText = String.format("Le %s de %s (%s) est passé sous %.2f (actuellement: %.2f)", 
                    metriqueLabel, cryptoName, symbol, alerte.getSeuilValeur(), currentValue);
                break;
            case VARIATION_HAUSSE:
                double variationHausse = ((currentValue - alerte.getValeurReference()) / alerte.getValeurReference()) * 100;
                conditionText = String.format("%s (%s) a augmenté de %.2f%% depuis votre alerte", 
                    cryptoName, symbol, variationHausse);
                break;
            case VARIATION_BAISSE:
                double variationBaisse = ((currentValue - alerte.getValeurReference()) / alerte.getValeurReference()) * 100;
                conditionText = String.format("%s (%s) a baissé de %.2f%% depuis votre alerte", 
                    cryptoName, symbol, Math.abs(variationBaisse));
                break;
        }
        
        return conditionText;
    }
    
    /**
     * Compte les alertes actives d'un utilisateur
     */
    public Long countActiveAlertes(Long userId) {
        return alerteRepository.countActiveByUtilisateurId(userId);
    }
}