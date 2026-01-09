package ams_crypto.serveur.Model.Service;


import java.util.List;

import org.springframework.stereotype.Service;

import ams_crypto.serveur.Model.Entity.Actif;
import ams_crypto.serveur.Model.Entity.CryptoMonnaie;
import ams_crypto.serveur.Model.Entity.Portefeuille;
import ams_crypto.serveur.Model.Entity.Transaction;
import ams_crypto.serveur.Model.Entity.Transaction.TypeTransaction;
import ams_crypto.serveur.Model.Repository.ActifRepository;
import ams_crypto.serveur.Model.Repository.PortefeuilleRepository;
import ams_crypto.serveur.Model.Repository.TransactionRepository;

@Service
public class TransactionService {

    private final PortefeuilleRepository portefeuillerRepository;
    private final TransactionRepository transactionRepository;
    private final ActifRepository actifRepository;

    public TransactionService(PortefeuilleRepository portefeuillerRepository,
                              TransactionRepository transactionRepository,
                              ActifRepository actifRepository) {
        this.portefeuillerRepository = portefeuillerRepository;
        this.transactionRepository = transactionRepository;
        this.actifRepository = actifRepository;
    }

    /**
     * Crée une nouvelle transaction et met à jour le portefeuille et l'actif associé
     */
    public void createTransaction(Portefeuille portefeuille, CryptoMonnaie cryptoMonnaie, Long nombre, String typeTransaction, Float montantTotal) {
        Transaction transaction = new Transaction();
        transaction.setPortefeuille(portefeuille);
        transaction.setCryptoMonnaie(cryptoMonnaie);
        transaction.setNombre(nombre);
        transaction.setTypeTransaction(TypeTransaction.valueOf(typeTransaction.toUpperCase()));
        transaction.setDate(new java.sql.Timestamp(System.currentTimeMillis()));
        transaction.setMontantTotal(montantTotal.doubleValue());

        Actif actif = actifRepository.getActifByPortefeuilleAndCrypto(portefeuille.getIdPortefeuille(), cryptoMonnaie.getIdCrypto());
        if(typeTransaction.equals("ACHAT")){
            if(actif == null){
                actif = new Actif();
                actif.setPortefeuille(portefeuille);
                actif.setCrypto(cryptoMonnaie);
                actif.setPossede(0L);
            }
            portefeuille.setSolde(portefeuille.getSolde() - montantTotal);
            actif.setPossede(actif.getPossede() + nombre);
        } 
        else if(typeTransaction.equals("VENTE") && actif != null && actif.getPossede() >= nombre){
            portefeuille.setSolde(portefeuille.getSolde() + montantTotal);
            actif.setPossede(actif.getPossede() - nombre);
        } else {
            throw new IllegalArgumentException("Type de transaction invalide: " + typeTransaction);
        }
        portefeuillerRepository.save(portefeuille);
        transactionRepository.save(transaction);
        System.out.println("Actif avant sauvegarde: " + actif.getPossede());
        actifRepository.save(actif);
    }

    /**
     * Récupère toutes les transactions associées à un portefeuille
     */
    public List<Transaction> getAllTransactionsByPortefeuille(Portefeuille portefeuille) {
        return transactionRepository.findAllByPortefeuilleId(portefeuille.getIdPortefeuille());
    }
}
