package ams_crypto.serveur.Model.DTO;

import ams_crypto.serveur.Model.Entity.CryptoMonnaie;

/**
 * DTO pour les actifs du portefeuille
 * Adapte les noms des propriétés pour le frontend
 */
public class Actif {
    
    private CryptoMonnaie cryptoMonnaie;
    private Long quantite;
    private Double prixAchatMoyen;
    
    public Actif() {}
    
    public Actif(CryptoMonnaie cryptoMonnaie, Long quantite) {
        this.cryptoMonnaie = cryptoMonnaie;
        this.quantite = quantite;
        this.prixAchatMoyen = 0.0; // Sera calculé séparément si besoin
    }
    
    public Actif(CryptoMonnaie cryptoMonnaie, Long quantite, Double prixAchatMoyen) {
        this.cryptoMonnaie = cryptoMonnaie;
        this.quantite = quantite;
        this.prixAchatMoyen = prixAchatMoyen;
    }

    public CryptoMonnaie getCryptoMonnaie() {
        return cryptoMonnaie;
    }

    public void setCryptoMonnaie(CryptoMonnaie cryptoMonnaie) {
        this.cryptoMonnaie = cryptoMonnaie;
    }

    public Long getQuantite() {
        return quantite;
    }

    public void setQuantite(Long quantite) {
        this.quantite = quantite;
    }

    public Double getPrixAchatMoyen() {
        return prixAchatMoyen;
    }

    public void setPrixAchatMoyen(Double prixAchatMoyen) {
        this.prixAchatMoyen = prixAchatMoyen;
    }
}
