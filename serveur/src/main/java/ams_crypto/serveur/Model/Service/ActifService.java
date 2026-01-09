package ams_crypto.serveur.Model.Service;

import java.util.List;
import java.util.stream.Collectors;

import org.springframework.stereotype.Service;

import ams_crypto.serveur.Model.DTO.ActifByPortefeuille;
import ams_crypto.serveur.Model.Entity.Actif;
import ams_crypto.serveur.Model.Repository.ActifRepository;
import ams_crypto.serveur.Model.Repository.TransactionRepository;

@Service
public class ActifService {
    
    private final ActifRepository actifRepository;
    private final TransactionRepository transactionRepository;

    public ActifService(ActifRepository actifRepository, TransactionRepository transactionRepository) {
        this.actifRepository = actifRepository;
        this.transactionRepository = transactionRepository;
    }

    /**
     * Retourne un actif spécifique par portefeuille et crypto
     */
    public Actif getActifByPortefeuilleAndCrypto(Long idCryptoMonnaie, Long idPortefeuille) {
        return actifRepository.getActifByPortefeuilleAndCrypto(idPortefeuille, idCryptoMonnaie);
    }

    /**
     * Retourne les actifs avec les noms de propriétés attendus par le frontend
     */
    public List<ams_crypto.serveur.Model.DTO.Actif> getActifByPortefeuille(Long idPortefeuille) {
        List<ActifByPortefeuille> actifs = actifRepository.getActifByPortefeuille(idPortefeuille);
        
        return actifs.stream().map(actif -> {
            // Calculer le prix d'achat moyen à partir des transactions
            Double prixAchatMoyen = transactionRepository.calculateAverageBuyPrice(
                idPortefeuille, 
                actif.getCryptoMonnaie().getIdCrypto()
            );
            
            return new ams_crypto.serveur.Model.DTO.Actif(
                actif.getCryptoMonnaie(),    // cryptoMonnaie
                actif.getNombre(),          // quantite
                prixAchatMoyen != null ? prixAchatMoyen : 0.0
            );
        }).collect(Collectors.toList());
    }
}