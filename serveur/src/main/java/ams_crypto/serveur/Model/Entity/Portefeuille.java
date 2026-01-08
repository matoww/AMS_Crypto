package ams_crypto.serveur.Model.Entity;

import java.util.List;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.Id;
import jakarta.persistence.OneToMany;
import jakarta.persistence.OneToOne;

@Entity
public class Portefeuille {
    @Id
    @GeneratedValue
    private Long idPortefeuille;

    @OneToOne
    @JsonIgnoreProperties({"portefeuille", "motDePasse"}) // Évite la boucle et cache le mot de passe
    private Utilisateur utilisateur;

    private Double solde;

    @OneToMany(mappedBy = "portefeuille")
    @JsonIgnore // Évite la référence circulaire Portefeuille -> Transaction -> Portefeuille
    private List<Transaction> transactions;

    public Portefeuille(Utilisateur utilisateur, Double solde, List<Transaction> transactions) {
        this.utilisateur = utilisateur;
        this.solde = solde;
        this.transactions = transactions;
    }

    public Portefeuille() {}

    public Utilisateur getUtilisateur() {
        return utilisateur;
    }

    public void setUtilisateur(Utilisateur utilisateur) {
        this.utilisateur = utilisateur;
    }

    public Double getSolde() {
        return solde;
    }

    public void setSolde(Double solde) {
        this.solde = solde;
    }

    public Long getIdPortefeuille() {
        return idPortefeuille;
    }

    public void setIdPortefeuille(Long idPortefeuille) {
        this.idPortefeuille = idPortefeuille;
    }

    public List<Transaction> getTransactions() {
        return transactions;
    }

    public void setTransactions(List<Transaction> transactions) {
        this.transactions = transactions;
    }
}