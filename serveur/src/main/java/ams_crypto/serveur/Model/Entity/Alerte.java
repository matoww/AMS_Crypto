package ams_crypto.serveur.Model.Entity;

import java.sql.Timestamp;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.Id;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;

@Entity
@Table(name = "alertes")
public class Alerte {
    
    @Id
    @GeneratedValue
    private Long idAlerte;
    
    @ManyToOne
    @JsonIgnoreProperties({"portefeuille", "motDePasse"})
    private Utilisateur utilisateur;
    
    @ManyToOne
    @JsonIgnoreProperties({"cryptoInfos", "transactions"})
    private CryptoMonnaie cryptoMonnaie;
    
    // Type de condition: SUPERIEUR, INFERIEUR, VARIATION_HAUSSE, VARIATION_BAISSE
    @Enumerated(EnumType.STRING)
    private TypeCondition typeCondition;
    
    // Type de métrique surveillée: PRIX, VOLUME, VARIATION
    @Enumerated(EnumType.STRING)
    private TypeMetrique typeMetrique;
    
    // Valeur seuil définie par l'utilisateur
    private Double seuilValeur;
    
    // Valeur de référence (prix au moment de la création pour les variations en %)
    private Double valeurReference;
    
    // Est-ce que l'alerte est active
    private Boolean active;
    
    // Est-ce que l'alerte a été déclenchée
    private Boolean declenchee;
    
    // Date de création
    private Timestamp dateCreation;
    
    // Date de déclenchement (si applicable)
    private Timestamp dateDeclenchement;
    
    // Message personnalisé (optionnel)
    private String messagePersonnalise;
    
    // Enums
    public enum TypeCondition {
        SUPERIEUR,      // Déclenche quand valeur > seuil
        INFERIEUR,      // Déclenche quand valeur < seuil
        VARIATION_HAUSSE,  // Déclenche quand variation > seuil %
        VARIATION_BAISSE   // Déclenche quand variation < -seuil %
    }
    
    public enum TypeMetrique {
        PRIX,
        VOLUME,
        VARIATION
    }
    
    public Alerte() {}
    
    public Alerte(Utilisateur utilisateur, CryptoMonnaie cryptoMonnaie, TypeCondition typeCondition, 
                  TypeMetrique typeMetrique, Double seuilValeur, Double valeurReference, String messagePersonnalise) {
        this.utilisateur = utilisateur;
        this.cryptoMonnaie = cryptoMonnaie;
        this.typeCondition = typeCondition;
        this.typeMetrique = typeMetrique;
        this.seuilValeur = seuilValeur;
        this.valeurReference = valeurReference;
        this.messagePersonnalise = messagePersonnalise;
        this.active = true;
        this.declenchee = false;
        this.dateCreation = new Timestamp(System.currentTimeMillis());
    }

    // Getters et Setters
    public Long getIdAlerte() {
        return idAlerte;
    }

    public void setIdAlerte(Long idAlerte) {
        this.idAlerte = idAlerte;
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

    public TypeCondition getTypeCondition() {
        return typeCondition;
    }

    public void setTypeCondition(TypeCondition typeCondition) {
        this.typeCondition = typeCondition;
    }

    public TypeMetrique getTypeMetrique() {
        return typeMetrique;
    }

    public void setTypeMetrique(TypeMetrique typeMetrique) {
        this.typeMetrique = typeMetrique;
    }

    public Double getSeuilValeur() {
        return seuilValeur;
    }

    public void setSeuilValeur(Double seuilValeur) {
        this.seuilValeur = seuilValeur;
    }

    public Double getValeurReference() {
        return valeurReference;
    }

    public void setValeurReference(Double valeurReference) {
        this.valeurReference = valeurReference;
    }

    public Boolean getActive() {
        return active;
    }

    public void setActive(Boolean active) {
        this.active = active;
    }

    public Boolean getDeclenchee() {
        return declenchee;
    }

    public void setDeclenchee(Boolean declenchee) {
        this.declenchee = declenchee;
    }

    public Timestamp getDateCreation() {
        return dateCreation;
    }

    public void setDateCreation(Timestamp dateCreation) {
        this.dateCreation = dateCreation;
    }

    public Timestamp getDateDeclenchement() {
        return dateDeclenchement;
    }

    public void setDateDeclenchement(Timestamp dateDeclenchement) {
        this.dateDeclenchement = dateDeclenchement;
    }

    public String getMessagePersonnalise() {
        return messagePersonnalise;
    }

    public void setMessagePersonnalise(String messagePersonnalise) {
        this.messagePersonnalise = messagePersonnalise;
    }
}