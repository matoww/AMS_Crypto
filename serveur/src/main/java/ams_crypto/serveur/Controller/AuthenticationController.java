package ams_crypto.serveur.Controller;

import org.springframework.web.bind.annotation.RestController;

import ams_crypto.serveur.Model.DTO.Connexion;
import ams_crypto.serveur.Model.DTO.Register;
import ams_crypto.serveur.Model.Entity.Utilisateur;
import ams_crypto.serveur.Model.Service.UtilisateurService;
import ams_crypto.serveur.Model.Service.Auth.JwtService;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.context.SecurityContextHolder;

import java.security.Security;
import java.util.Map;


@RestController
@RequestMapping("/auth")
public class AuthenticationController {

    @Autowired
    private JwtService jwtService;

    @Autowired
    private UtilisateurService utilisateurService;

    @PostMapping("/login")
    public ResponseEntity<java.util.Map<String, Object>> connexion(@RequestBody Connexion connexion) {
        Utilisateur user = utilisateurService.getUtilisateurByEmail(connexion.getEmail());

        if (user == null || !utilisateurService.checkPassword(user, connexion.getMotDePasse())) {
            return ResponseEntity.status(401).body(Map.of("error", "Invalid credentials"));
        }

        String token = jwtService.generateToken(user);

        return ResponseEntity.ok(
            Map.of(
                "token", token,
                "type", "Bearer"
            )
        );
    }
    
    @PostMapping("/register")
    public String register(@RequestBody Register register) {
        Utilisateur newUser = new Utilisateur();
        newUser.setNomUtilisateur(register.getNomUtilisateur());
        newUser.setEmail(register.getEmail());
        newUser.setMotDePasse(register.getMotDePasse());
        utilisateurService.saveUtilisateur(newUser);
        return "User registered successfully";
    }

    @PostMapping("/testRole")
    //récupère le role de l'utilisateur à partir de la session créée
    public String role(){
        SecurityContextHolder.getContext().getAuthentication().getAuthorities();
        System.out.println("Role de l'utilisateur : " + SecurityContextHolder.getContext().getAuthentication().getAuthorities());
        return "Role retrieved successfully";
    }
    
}
