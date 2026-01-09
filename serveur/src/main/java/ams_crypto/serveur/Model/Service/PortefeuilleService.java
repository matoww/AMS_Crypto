package ams_crypto.serveur.Model.Service;

import org.springframework.stereotype.Service;

import ams_crypto.serveur.Model.Entity.Portefeuille;
import ams_crypto.serveur.Model.Repository.PortefeuilleRepository;

@Service
public class PortefeuilleService {
    
    private final PortefeuilleRepository portefeuilleRepository;

    public PortefeuilleService(PortefeuilleRepository portefeuilleRepository) {
        this.portefeuilleRepository = portefeuilleRepository;
    }

    /**
     * Récupère le portefeuille d'un utilisateur par son ID
     */
    public Portefeuille getPortefeuilleByIdUtilisateur(Long idUtilisateur) {
        return portefeuilleRepository.getPortefeuilleByIdUtilisateur(idUtilisateur);
    }
}
