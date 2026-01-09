package ams_crypto.serveur.Controller;

import java.util.List;
import java.util.Map;

import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

import ams_crypto.serveur.Model.Entity.Favori;
import ams_crypto.serveur.Model.Service.FavoriService;

@RestController
public class FavoriController {
    
    private final FavoriService favoriService;

    public FavoriController(FavoriService favoriService) {
        this.favoriService = favoriService;
    }
    
    /**
     * Récupère tous les favoris de l'utilisateur connecté
     * GET /favoris
     */
    @GetMapping("/favoris")
    public ResponseEntity<?> getFavoris(@AuthenticationPrincipal Long userId) {
        try {
            List<Favori> favoris = favoriService.getFavorisByUserId(userId);
            return ResponseEntity.ok(favoris);
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }
    
    /**
     * Ajoute une crypto aux favoris
     * POST /favoris/add
     * Body: { "cryptoName": "Bitcoin" }
     */
    @PostMapping("/favoris/add")
    public ResponseEntity<?> addFavori(
            @AuthenticationPrincipal Long userId,
            @RequestBody Map<String, String> body) {
        try {
            String cryptoName = body.get("cryptoName");
            Favori favori = favoriService.addFavori(userId, cryptoName);
            return ResponseEntity.ok(favori);
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }
    
    /**
     * Supprime une crypto des favoris
     * POST /favoris/remove
     * Body: { "cryptoName": "Bitcoin" }
     */
    @PostMapping("/favoris/remove")
    public ResponseEntity<?> removeFavori(
            @AuthenticationPrincipal Long userId,
            @RequestBody Map<String, String> body) {
        try {
            String cryptoName = body.get("cryptoName");
            favoriService.removeFavori(userId, cryptoName);
            return ResponseEntity.ok(Map.of("success", true, "message", "Favori supprimé"));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }
    
    /**
     * Toggle favori (ajoute ou supprime)
     * POST /favoris/toggle
     * Body: { "cryptoName": "Bitcoin" }
     * Retourne: { "isFavori": true/false }
     */
    @PostMapping("/favoris/toggle")
    public ResponseEntity<?> toggleFavori(
            @AuthenticationPrincipal Long userId,
            @RequestBody Map<String, String> body) {
        try {
            String cryptoName = body.get("cryptoName");
            boolean isFavori = favoriService.toggleFavori(userId, cryptoName);
            return ResponseEntity.ok(Map.of("isFavori", isFavori));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }
    
    /**
     * Vérifie si une crypto est en favori
     * GET /favoris/check/{cryptoName}
     */
    @GetMapping("/favoris/check/{cryptoName}")
    public ResponseEntity<?> checkFavori(
            @AuthenticationPrincipal Long userId,
            @PathVariable String cryptoName) {
        try {
            boolean isFavori = favoriService.isFavori(userId, cryptoName);
            return ResponseEntity.ok(Map.of("isFavori", isFavori));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }
}