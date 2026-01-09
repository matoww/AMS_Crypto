package ams_crypto.serveur.Model.Service;

import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import ams_crypto.serveur.Model.Entity.CryptoMonnaie;
import ams_crypto.serveur.Model.Entity.Favori;
import ams_crypto.serveur.Model.Entity.Utilisateur;
import ams_crypto.serveur.Model.Repository.CryptoMonnaieRepository;
import ams_crypto.serveur.Model.Repository.FavoriRepository;
import ams_crypto.serveur.Model.Repository.UtilisateurRepository;

@Service
public class FavoriService {
    
    private final FavoriRepository favoriRepository;
    private final UtilisateurRepository utilisateurRepository;
    private final CryptoMonnaieRepository cryptoMonnaieRepository;

    public FavoriService(FavoriRepository favoriRepository,
                        UtilisateurRepository utilisateurRepository,
                        CryptoMonnaieRepository cryptoMonnaieRepository) {
        this.favoriRepository = favoriRepository;
        this.utilisateurRepository = utilisateurRepository;
        this.cryptoMonnaieRepository = cryptoMonnaieRepository;
    }
    
    /**
     * Récupère tous les favoris d'un utilisateur
     */
    public List<Favori> getFavorisByUserId(Long userId) {
        return favoriRepository.findByUtilisateurId(userId);
    }
    
    /**
     * Ajoute une crypto aux favoris
     */
    public Favori addFavori(Long userId, String cryptoName) {
        // Vérifier si déjà en favori
        CryptoMonnaie crypto = cryptoMonnaieRepository.findByName(cryptoName);
        if (crypto == null) {
            throw new IllegalArgumentException("Crypto non trouvée: " + cryptoName);
        }
        
        if (favoriRepository.existsByUtilisateurIdAndCryptoId(userId, crypto.getIdCrypto())) {
            throw new IllegalArgumentException("Cette crypto est déjà dans vos favoris");
        }
        
        Utilisateur user = utilisateurRepository.findById(userId).orElse(null);
        if (user == null) {
            throw new IllegalArgumentException("Utilisateur non trouvé");
        }
        
        Favori favori = new Favori(user, crypto);
        return favoriRepository.save(favori);
    }
    
    /**
     * Supprime une crypto des favoris
     */
    @Transactional
    public void removeFavori(Long userId, String cryptoName) {
        CryptoMonnaie crypto = cryptoMonnaieRepository.findByName(cryptoName);
        if (crypto == null) {
            throw new IllegalArgumentException("Crypto non trouvée: " + cryptoName);
        }
        
        Favori favori = favoriRepository.findByUtilisateurIdAndCryptoId(userId, crypto.getIdCrypto());
        if (favori != null) {
            favoriRepository.delete(favori);
        }
    }
    
    /**
     * Vérifie si une crypto est en favori
     */
    public boolean isFavori(Long userId, String cryptoName) {
        CryptoMonnaie crypto = cryptoMonnaieRepository.findByName(cryptoName);
        if (crypto == null) {
            return false;
        }
        return favoriRepository.existsByUtilisateurIdAndCryptoId(userId, crypto.getIdCrypto());
    }
    
    /**
     * Toggle favori (ajoute si absent, supprime si présent)
     */
    @Transactional
    public boolean toggleFavori(Long userId, String cryptoName) {
        CryptoMonnaie crypto = cryptoMonnaieRepository.findByName(cryptoName);
        if (crypto == null) {
            throw new IllegalArgumentException("Crypto non trouvée: " + cryptoName);
        }
        
        Favori existingFavori = favoriRepository.findByUtilisateurIdAndCryptoId(userId, crypto.getIdCrypto());
        
        if (existingFavori != null) {
            favoriRepository.delete(existingFavori);
            return false; // N'est plus en favori
        } else {
            Utilisateur user = utilisateurRepository.findById(userId).orElse(null);
            if (user == null) {
                throw new IllegalArgumentException("Utilisateur non trouvé");
            }
            Favori favori = new Favori(user, crypto);
            favoriRepository.save(favori);
            return true; // Est maintenant en favori
        }
    }
}