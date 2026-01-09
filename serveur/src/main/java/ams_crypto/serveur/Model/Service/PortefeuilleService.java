package ams_crypto.serveur.Model.Service;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import ams_crypto.serveur.Model.Entity.Portefeuille;
import ams_crypto.serveur.Model.Repository.PortefeuilleRepository;

@Service
public class PortefeuilleService {
    
    @Autowired
    private PortefeuilleRepository portefeuilleRepository;

    /**
     * Récupère le portefeuille d'un utilisateur par son ID
     */
    public Portefeuille getPortefeuilleByIdUtilisateur(Long idUtilisateur) {
        return portefeuilleRepository.getPortefeuilleByIdUtilisateur(idUtilisateur);
    }
}
