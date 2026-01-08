package ams_crypto.serveur.Model.Entity;

import java.sql.Timestamp;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.Id;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;

@Entity
@Table(name = "favoris", uniqueConstraints = {
    @UniqueConstraint(columnNames = {"utilisateur_id", "crypto_monnaie_id_crypto"})
})
public class Favori {
    
    @Id
    @GeneratedValue
    private Long idFavori;
    
    @ManyToOne
    @JsonIgnoreProperties({"portefeuille", "motDePasse"})
    private Utilisateur utilisateur;
    
    @ManyToOne
    @JsonIgnoreProperties({"cryptoInfos", "transactions"})
    private CryptoMonnaie cryptoMonnaie;
    
    private Timestamp dateAjout;
    
    public Favori() {}
    
    public Favori(Utilisateur utilisateur, CryptoMonnaie cryptoMonnaie) {
        this.utilisateur = utilisateur;
        this.cryptoMonnaie = cryptoMonnaie;
        this.dateAjout = new Timestamp(System.currentTimeMillis());
    }

    public Long getIdFavori() {
        return idFavori;
    }

    public void setIdFavori(Long idFavori) {
        this.idFavori = idFavori;
    }

    public Utilisateur getUtilisateur() {
        return utilisateur;
    }

    public void setUtilisateur(Utilisateur utilisateur) {
        this.utilisateur = utilisateur;
    }

    public CryptoMonnaie getCryptoMonnaie() {
        return cryptoMonnaie;
    }

    public void setCryptoMonnaie(CryptoMonnaie cryptoMonnaie) {
        this.cryptoMonnaie = cryptoMonnaie;
    }

    public Timestamp getDateAjout() {
        return dateAjout;
    }

    public void setDateAjout(Timestamp dateAjout) {
        this.dateAjout = dateAjout;
    }
}