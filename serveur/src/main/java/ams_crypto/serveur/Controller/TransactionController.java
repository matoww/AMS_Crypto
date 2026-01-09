package ams_crypto.serveur.Controller;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

import ams_crypto.serveur.Model.DTO.Transactionrequest;
import ams_crypto.serveur.Model.Entity.CryptoMonnaie;
import ams_crypto.serveur.Model.Entity.Portefeuille;
import ams_crypto.serveur.Model.Service.CryptoMonnaieService;
import ams_crypto.serveur.Model.Service.PortefeuilleService;
import ams_crypto.serveur.Model.Service.TransactionService;

@RestController
public class TransactionController {

    private final TransactionService transactionService;
    private final PortefeuilleService portefeuilleService;
    private final CryptoMonnaieService cryptoMonnaieService;

    public TransactionController(TransactionService transactionService, PortefeuilleService portefeuilleService, CryptoMonnaieService cryptoMonnaieService) {
        this.transactionService = transactionService;
        this.portefeuilleService = portefeuilleService;
        this.cryptoMonnaieService = cryptoMonnaieService;
    }

    /**
     * Crée une nouvelle transaction (achat/vente)
     * POST /newTransaction
     */
    @PostMapping("/newTransaction")
    public ResponseEntity<?> createTransaction(@RequestBody Transactionrequest request, @AuthenticationPrincipal Long userId) {
        // Récupérer l'utilisateur enregistrés dans la session (à voir)
        Portefeuille portefeuille = portefeuilleService.getPortefeuilleByIdUtilisateur(userId);
        CryptoMonnaie cryptoMonnaie = cryptoMonnaieService.getCryptoMonnaieByName(request.getCryptoMonnaieName());
        
        float montantTotal = request.getNombre() * cryptoMonnaie.getCryptoInfos().get(0).getPrixUSD();
        
        if(portefeuille.getSolde()<montantTotal && request.getTypeTransaction().equals("ACHAT")){
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body("Solde insuffisant pour cette transaction.");
        }
        else{
            // Effectuer la transaction
            try{
                transactionService.createTransaction(portefeuille, cryptoMonnaie, request.getNombre(), request.getTypeTransaction(), montantTotal);
            } catch (Exception e) {
                return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body("Erreur lors de la transaction.");
            }
            return ResponseEntity.status(HttpStatus.CREATED).body("Transaction effectuée avec succès.");
        }
    }

    /**
     * Récupère toutes les transactions de l'utilisateur
     * POST /getAllTransactions
     */
    @PostMapping("/getAllTransactions")
    public ResponseEntity<?> getAllTransactions(@AuthenticationPrincipal Long userId) {
        // Récupérer l'utilisateur enregistrés dans la session (à voir)
        Portefeuille portefeuille = portefeuilleService.getPortefeuilleByIdUtilisateur(userId);
        
        return ResponseEntity.status(HttpStatus.OK).body(transactionService.getAllTransactionsByPortefeuille(portefeuille));
    }
}
