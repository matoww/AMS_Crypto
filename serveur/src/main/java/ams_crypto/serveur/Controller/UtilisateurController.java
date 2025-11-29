package ams_crypto.serveur.Controller;

import org.springframework.web.bind.annotation.RestController;

import ams_crypto.serveur.Model.DTO.Connexion;
import ams_crypto.serveur.Model.Entity.Utilisateur;
import ams_crypto.serveur.Model.Service.UtilisateurService;
import ams_crypto.serveur.Model.Service.Auth.JwtService;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;


@RestController
public class UtilisateurController {

    @Autowired
    private JwtService jwtService;

    @Autowired
    private UtilisateurService utilisateurService;

    @PostMapping("/login")
    public String connexion(@RequestBody Connexion connexion) {
        Utilisateur user = utilisateurService.getUtilisateurById(connexion.getId());

        if (user == null || !utilisateurService.checkPassword(user, connexion.getMotDePasse())) {
            return "Invalid credentials";
        }

        String token = jwtService.generateToken(user);

        return token;
    }
    
    
}