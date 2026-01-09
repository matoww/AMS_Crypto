package ams_crypto.serveur.Model.Service;

import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;

import ams_crypto.serveur.Model.Entity.Portefeuille;
import ams_crypto.serveur.Model.Entity.Utilisateur;
import ams_crypto.serveur.Model.Repository.UtilisateurRepository;

@Service
public class UtilisateurService {
    
    private final UtilisateurRepository utilisateurRepository;
    private final BCryptPasswordEncoder passwordEncoder;

    public UtilisateurService(UtilisateurRepository utilisateurRepository, BCryptPasswordEncoder passwordEncoder) {
        this.utilisateurRepository = utilisateurRepository;
        this.passwordEncoder = passwordEncoder;
    }

    /**
     * Récupère un utilisateur par son ID
     */
    public Utilisateur getUtilisateurById(Long id) {
        return utilisateurRepository.findById(id).orElse(null);
    }

    /**
     * Récupère un utilisateur par son nom d'utilisateur
     */
    public Utilisateur getUtilisateurByNomUtilisateur(String nomUtilisateur) {
        return utilisateurRepository.findByNomUtilisateur(nomUtilisateur);
    }

    /**
     * Récupère un utilisateur par son email
     */
    public Utilisateur getUtilisateurByEmail(String email) {
        return utilisateurRepository.findByEmail(email);
    }

    /**
     * Sauvegarde un utilisateur avec un portefeuille associé
     */
    public Utilisateur saveUtilisateur(Utilisateur utilisateur) {
        Portefeuille portefeuille=new Portefeuille();
        portefeuille.setUtilisateur(utilisateur);
        portefeuille.setSolde(0.0);
        utilisateur.setMotDePasse(passwordEncoder.encode(utilisateur.getMotDePasse()));
        utilisateur.setRole("USER");
        utilisateur.setPortefeuille(portefeuille);
        return utilisateurRepository.save(utilisateur);
    }

    /**
     * Vérifie si le mot de passe correspond à l'utilisateur
     */
    public boolean checkPassword(Utilisateur utilisateur, String rawPassword) {
        return passwordEncoder.matches(rawPassword, utilisateur.getMotDePasse());
    }
}