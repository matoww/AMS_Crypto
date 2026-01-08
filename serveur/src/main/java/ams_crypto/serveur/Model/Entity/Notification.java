package ams_crypto.serveur.Model.Entity;

import java.sql.Timestamp;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.Id;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;

@Entity
@Table(name = "notifications")
public class Notification {
    
    @Id
    @GeneratedValue
    private Long idNotification;
    
    @ManyToOne
    @JsonIgnoreProperties({"portefeuille", "motDePasse"})
    private Utilisateur utilisateur;
    
    @ManyToOne
    @JsonIgnoreProperties({"utilisateur", "cryptoMonnaie"})
    private Alerte alerte;
    
    // Message de la notification
    private String message;
    
    // Valeur qui a déclenché l'alerte
    private Double valeurDeclenchement;
    
    // Date de création
    private Timestamp dateCreation;
    
    // Est-ce que la notification a été lue
    private Boolean lue;
    
    public Notification() {}
    
    public Notification(Utilisateur utilisateur, Alerte alerte, String message, Double valeurDeclenchement) {
        this.utilisateur = utilisateur;
        this.alerte = alerte;
        this.message = message;
        this.valeurDeclenchement = valeurDeclenchement;
        this.dateCreation = new Timestamp(System.currentTimeMillis());
        this.lue = false;
    }

    // Getters et Setters
    public Long getIdNotification() {
        return idNotification;
    }

    public void setIdNotification(Long idNotification) {
        this.idNotification = idNotification;
    }

    public Utilisateur getUtilisateur() {
        return utilisateur;
    }

    public void setUtilisateur(Utilisateur utilisateur) {
        this.utilisateur = utilisateur;
    }

    public Alerte getAlerte() {
        return alerte;
    }

    public void setAlerte(Alerte alerte) {
        this.alerte = alerte;
    }

    public String getMessage() {
        return message;
    }

    public void setMessage(String message) {
        this.message = message;
    }

    public Double getValeurDeclenchement() {
        return valeurDeclenchement;
    }

    public void setValeurDeclenchement(Double valeurDeclenchement) {
        this.valeurDeclenchement = valeurDeclenchement;
    }

    public Timestamp getDateCreation() {
        return dateCreation;
    }

    public void setDateCreation(Timestamp dateCreation) {
        this.dateCreation = dateCreation;
    }

    public Boolean getLue() {
        return lue;
    }

    public void setLue(Boolean lue) {
        this.lue = lue;
    }
}