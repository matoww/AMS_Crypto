package ams_crypto.serveur.Controller;

import java.util.Map;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import ams_crypto.serveur.Model.Service.PasswordResetTokenService;

@RestController
@RequestMapping("/auth")
public class PasswordResetController {
    
    private final PasswordResetTokenService passwordResetService;

    public PasswordResetController(PasswordResetTokenService passwordResetService) {
        this.passwordResetService = passwordResetService;
    }
    
    /**
     * Demande de réinitialisation de mot de passe
     * POST /auth/forgot-password
     * Body: { "email": "user@example.com" }
     */
    @PostMapping("/forgot-password")
    public ResponseEntity<?> forgotPassword(@RequestBody Map<String, String> body) {
        String email = body.get("email");
        
        if (email == null || email.trim().isEmpty()) {
            return ResponseEntity.badRequest().body(Map.of(
                "success", false,
                "message", "Email requis"
            ));
        }
        
        passwordResetService.initiatePasswordReset(email.trim().toLowerCase());
        
        // Toujours retourner succès pour ne pas révéler si l'email existe
        return ResponseEntity.ok(Map.of(
            "success", true,
            "message", "Si un compte existe avec cet email, vous recevrez un lien de réinitialisation."
        ));
    }
    
    /**
     * Vérifie si un token est valide
     * GET /auth/validate-reset-token?token=xxx
     */
    @GetMapping("/validate-reset-token")
    public ResponseEntity<?> validateResetToken(@RequestParam String token) {
        boolean valid = passwordResetService.validateToken(token);
        
        return ResponseEntity.ok(Map.of(
            "valid", valid,
            "message", valid ? "Token valide" : "Token invalide ou expiré"
        ));
    }
    
    /**
     * Réinitialise le mot de passe
     * POST /auth/reset-password
     * Body: { "token": "xxx", "newPassword": "xxx" }
     */
    @PostMapping("/reset-password")
    public ResponseEntity<?> resetPassword(@RequestBody Map<String, String> body) {
        String token = body.get("token");
        String newPassword = body.get("newPassword");
        
        if (token == null || token.trim().isEmpty()) {
            return ResponseEntity.badRequest().body(Map.of(
                "success", false,
                "message", "Token requis"
            ));
        }
        
        if (newPassword == null || newPassword.length() < 6) {
            return ResponseEntity.badRequest().body(Map.of(
                "success", false,
                "message", "Le mot de passe doit contenir au moins 6 caractères"
            ));
        }
        
        boolean reset = passwordResetService.resetPassword(token, newPassword);
        
        if (reset) {
            return ResponseEntity.ok(Map.of(
                "success", true,
                "message", "Mot de passe réinitialisé avec succès"
            ));
        } else {
            return ResponseEntity.badRequest().body(Map.of(
                "success", false,
                "message", "Token invalide ou expiré"
            ));
        }
    }
}