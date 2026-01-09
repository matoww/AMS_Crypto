package ams_crypto.serveur.Controller;

import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RestController;

import ams_crypto.serveur.Model.Service.ActifService;
import ams_crypto.serveur.Model.Service.PortefeuilleService;

@RestController
public class UtilisateurController {
    
    public final PortefeuilleService portefeuilleService;
    public final ActifService actifService;

    public UtilisateurController(PortefeuilleService portefeuilleService, ActifService actifService) {
        this.portefeuilleService = portefeuilleService;
        this.actifService = actifService;
    }

    /**
     * Récupère le portefeuille de l'utilisateur
     * POST /getPortefeuille
     */
    @PostMapping("/getPortefeuille")
    public ResponseEntity<?> getPortefeuille(@AuthenticationPrincipal Long userId) {
        return ResponseEntity.ok(portefeuilleService.getPortefeuilleByIdUtilisateur(userId));
    }

    /**
     * Récupère l'actif de l'utilisateur
     * POST /getActif
     */
    @PostMapping("/getActif")
    public ResponseEntity<?> getActif(@AuthenticationPrincipal Long userId) {
        Long idPortefeuille = portefeuilleService.getPortefeuilleByIdUtilisateur(userId).getIdPortefeuille();
        return ResponseEntity.ok(actifService.getActifByPortefeuille(idPortefeuille));
    }
}
