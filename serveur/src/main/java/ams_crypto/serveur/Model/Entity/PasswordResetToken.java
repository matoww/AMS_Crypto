package ams_crypto.serveur.Model.Entity;

import java.sql.Timestamp;
import java.time.LocalDateTime;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.Id;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;

@Entity
@Table(name = "password_reset_tokens")
public class PasswordResetToken {
    
    // Durée de validité du token en minutes
    private static final int EXPIRATION_MINUTES = 30;
    
    @Id
    @GeneratedValue
    private Long id;
    
    private String token;
    
    @ManyToOne
    private Utilisateur utilisateur;
    
    private Timestamp dateExpiration;
    
    private Boolean utilise;
    
    public PasswordResetToken() {}
    
    public PasswordResetToken(String token, Utilisateur utilisateur) {
        this.token = token;
        this.utilisateur = utilisateur;
        this.dateExpiration = Timestamp.valueOf(LocalDateTime.now().plusMinutes(EXPIRATION_MINUTES));
        this.utilise = false;
    }
    
    public boolean isExpired() {
        return new Timestamp(System.currentTimeMillis()).after(this.dateExpiration);
    }
    
    public boolean isValid() {
        return !this.utilise && !isExpired();
    }

    // Getters et Setters
    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getToken() {
        return token;
    }

    public void setToken(String token) {
        this.token = token;
    }

    public Utilisateur getUtilisateur() {
        return utilisateur;
    }

    public void setUtilisateur(Utilisateur utilisateur) {
        this.utilisateur = utilisateur;
    }

    public Timestamp getDateExpiration() {
        return dateExpiration;
    }

    public void setDateExpiration(Timestamp dateExpiration) {
        this.dateExpiration = dateExpiration;
    }

    public Boolean getUtilise() {
        return utilise;
    }

    public void setUtilise(Boolean utilise) {
        this.utilise = utilise;
    }
}