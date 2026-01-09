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
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

import ams_crypto.serveur.Model.Entity.Alerte;
import ams_crypto.serveur.Model.Service.AlerteService;

@RestController
public class AlerteController {

    private final AlerteService alerteService;

    public AlerteController(AlerteService alerteService) {
        this.alerteService = alerteService;
    }
    
    /**
     * Récupère toutes les alertes de l'utilisateur
     * GET /alertes
     */
    @GetMapping("/alertes")
    public ResponseEntity<?> getAlertes(@AuthenticationPrincipal Long userId) {
        try {
            List<Alerte> alertes = alerteService.getAlertesByUserId(userId);
            return ResponseEntity.ok(alertes);
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }
    
    /**
     * Récupère les alertes actives de l'utilisateur
     * GET /alertes/active
     */
    @GetMapping("/alertes/active")
    public ResponseEntity<?> getActiveAlertes(@AuthenticationPrincipal Long userId) {
        try {
            List<Alerte> alertes = alerteService.getActiveAlertesByUserId(userId);
            return ResponseEntity.ok(alertes);
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(e.getMessage());
        }
    }
    
    /**
     * Récupère les alertes pour une crypto spécifique
     * GET /alertes/crypto/{cryptoName}
     */
    @GetMapping("/alertes/crypto/{cryptoName}")
    public ResponseEntity<?> getAlertesByCrypto(
            @AuthenticationPrincipal Long userId,
            @PathVariable String cryptoName) {
        try {
            List<Alerte> alertes = alerteService.getAlertesByUserIdAndCrypto(userId, cryptoName);
            return ResponseEntity.ok(alertes);
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(e.getMessage());
        }
    }
    
    /**
     * Crée une nouvelle alerte
     * POST /alertes/create
     * Body: {
     *   "cryptoName": "Bitcoin",
     *   "typeCondition": "SUPERIEUR",  // SUPERIEUR, INFERIEUR, VARIATION_HAUSSE, VARIATION_BAISSE
     *   "typeMetrique": "PRIX",        // PRIX, VOLUME, VARIATION
     *   "seuilValeur": 100000,
     *   "valeurReference": 95000,      // Optionnel, pour les variations en %
     *   "messagePersonnalise": ""      // Optionnel
     * }
     */
    @PostMapping("/alertes/create")
    public ResponseEntity<?> createAlerte(
            @AuthenticationPrincipal Long userId,
            @RequestBody Map<String, Object> body) {
        try {
            String cryptoName = (String) body.get("cryptoName");
            String typeCondition = (String) body.get("typeCondition");
            String typeMetrique = (String) body.get("typeMetrique");
            Double seuilValeur = ((Number) body.get("seuilValeur")).doubleValue();
            Double valeurReference = body.get("valeurReference") != null 
                ? ((Number) body.get("valeurReference")).doubleValue() 
                : null;
            String messagePersonnalise = (String) body.getOrDefault("messagePersonnalise", "");
            
            Alerte alerte = alerteService.createAlerte(
                userId, cryptoName, typeCondition, typeMetrique, 
                seuilValeur, valeurReference, messagePersonnalise
            );
            
            return ResponseEntity.ok(alerte);
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(e.getMessage());
        }
    }
    
    /**
     * Supprime une alerte
     * DELETE /alertes/{alerteId}
     */
    @DeleteMapping("/alertes/{alerteId}")
    public ResponseEntity<?> deleteAlerte(
            @AuthenticationPrincipal Long userId,
            @PathVariable Long alerteId) {
        try {
            alerteService.deleteAlerte(userId, alerteId);
            return ResponseEntity.ok(Map.of("success", true, "message", "Alerte supprimée"));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(e.getMessage());
        }
    }
    
    /**
     * Active/Désactive une alerte
     * POST /alertes/toggle/{alerteId}
     */
    @PostMapping("/alertes/toggle/{alerteId}")
    public ResponseEntity<?> toggleAlerte(
            @AuthenticationPrincipal Long userId,
            @PathVariable Long alerteId) {
        try {
            Alerte alerte = alerteService.toggleAlerte(userId, alerteId);
            if (alerte != null) {
                return ResponseEntity.ok(alerte);
            }
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body("Alerte non trouvée");
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(e.getMessage());
        }
    }
    
    /**
     * Compte les alertes actives
     * GET /alertes/count
     */
    @GetMapping("/alertes/count")
    public ResponseEntity<?> countActiveAlertes(@AuthenticationPrincipal Long userId) {
        try {
            Long count = alerteService.countActiveAlertes(userId);
            return ResponseEntity.ok(Map.of("count", count));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(e.getMessage());
        }
    }
}