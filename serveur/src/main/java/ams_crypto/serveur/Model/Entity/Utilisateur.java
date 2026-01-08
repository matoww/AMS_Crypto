package ams_crypto.serveur.Model.Entity;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.Id;
import jakarta.persistence.OneToOne;
import jakarta.persistence.Table;

@Entity
@Table(name = "utilisateur")
public class Utilisateur {

    @Id
    @GeneratedValue
    private Long id;
    private String nomUtilisateur;

    @JsonIgnore // Ne jamais exposer le mot de passe dans les réponses JSON
    private String motDePasse;

    private String role;

    @OneToOne(cascade = CascadeType.ALL)
    @JsonIgnoreProperties({"utilisateur"}) // Évite la boucle Utilisateur -> Portefeuille -> Utilisateur
    private Portefeuille portefeuille;

    @Column(unique = true)
    private String email;

    public Utilisateur() {}

    public Utilisateur(String nomUtilisateur, String motDePasse, String role, String email, Portefeuille portefeuille) {
        this.nomUtilisateur = nomUtilisateur;
        this.motDePasse = motDePasse;
        this.role = role;
        this.email = email;
        this.portefeuille = portefeuille;
    }

    // Getters and setters
    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getNomUtilisateur() {
        return nomUtilisateur;
    }

    public void setNomUtilisateur(String nomUtilisateur) {
        this.nomUtilisateur = nomUtilisateur;
    }

    public String getMotDePasse() {
        return motDePasse;
    }

    public void setMotDePasse(String motDePasse) {
        this.motDePasse = motDePasse;
    }

    public String getRole() {
        return role;
    }

    public void setRole(String role) {
        this.role = role;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public Portefeuille getPortefeuille() {
        return portefeuille;
    }

    public void setPortefeuille(Portefeuille portefeuille) {
        this.portefeuille = portefeuille;
    }
}