package ams_crypto.serveur.Controller;

import org.springframework.web.bind.annotation.RestController;

import ams_crypto.serveur.Model.DTO.Connexion;
import ams_crypto.serveur.Model.DTO.JwtResponse;
import ams_crypto.serveur.Model.DTO.RefreshTokenRequest;
import ams_crypto.serveur.Model.DTO.Register;
import ams_crypto.serveur.Model.Entity.RefreshToken;
import ams_crypto.serveur.Model.Entity.Utilisateur;
import ams_crypto.serveur.Model.Service.RefreshTokenService;
import ams_crypto.serveur.Model.Service.UtilisateurService;
import ams_crypto.serveur.Model.Service.Auth.JwtService;

import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.http.ResponseEntity;

import java.util.Map;


@RestController
@RequestMapping("/auth")
public class AuthenticationController {

    private final JwtService jwtService;
    private final UtilisateurService utilisateurService;
    private final RefreshTokenService refreshTokenService;

    public AuthenticationController(JwtService jwtService, UtilisateurService utilisateurService, RefreshTokenService refreshTokenService) {
        this.jwtService = jwtService;
        this.utilisateurService = utilisateurService;
        this.refreshTokenService = refreshTokenService;
    }

    /** 
     * Endpoint de connexion
     * POST /auth/login
     */
    @PostMapping("/login")
    public ResponseEntity<java.util.Map<String, Object>> connexion(@RequestBody Connexion connexion) {
        Utilisateur user = utilisateurService.getUtilisateurByEmail(connexion.getEmail());

        if (user == null || !utilisateurService.checkPassword(user, connexion.getMotDePasse())) {
            return ResponseEntity.status(401).body(Map.of("error", "Invalid credentials"));
        }

        String token = jwtService.generateToken(user);
        if(refreshTokenService.findByUserId(user.getId()).isEmpty()) {
            String refreshToken = refreshTokenService.createRefreshToken(user.getId()).getToken();
            return ResponseEntity.ok(
                Map.of(
                    "token", token,
                    "type", "Bearer",
                    "role", user.getRole(),
                    "userName", user.getNomUtilisateur(),
                    "refreshToken", refreshToken
                )
            );
        }
        else {
            String refreshToken = refreshTokenService.findByUserId(user.getId()).get().getToken();
            return ResponseEntity.ok(
            Map.of(
                "token", token,
                "type", "Bearer",
                "role", user.getRole(),
                "userName", user.getNomUtilisateur(),
                "refreshToken", refreshToken
                )
            );
        }
    }

    /**
     * Endpoint d'enregistrement
     * POST /auth/register
     */
    @PostMapping("/register")
    public String register(@RequestBody Register register) {
        Utilisateur newUser = new Utilisateur();
        newUser.setNomUtilisateur(register.getNomUtilisateur());
        newUser.setEmail(register.getEmail());
        newUser.setMotDePasse(register.getMotDePasse());
        utilisateurService.saveUtilisateur(newUser);
        return "User registered successfully";
    }

    /**
     * Endpoint de rafraîchissement du token
     * POST /auth/refresh
     */
    @PostMapping("/refresh")
    public ResponseEntity<?> refreshToken(@RequestBody RefreshTokenRequest token) {
        // 1. On récupère et vérifie le token (Logique métier)
        // On obtient ici directement l'entité RefreshToken (ou une exception)
        RefreshToken refreshToken = refreshTokenService.findByToken(token.getRefreshToken())
                .map(tokenEntity -> refreshTokenService.verifyExpiration(tokenEntity))
                .orElseThrow(() -> new RuntimeException("Refresh token non valide ou expiré"));

        String accessToken = jwtService.generateToken(refreshToken.getUtilisateur());

        return ResponseEntity.ok(new JwtResponse(accessToken, token.getRefreshToken()));
    }
}
