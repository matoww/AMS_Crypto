package ams_crypto.serveur.Model.Entity;

import java.sql.Timestamp;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.Id;
import jakarta.persistence.ManyToOne;

@Entity
public class Transaction {
    @Id
    @GeneratedValue
    private Long idTransaction;

    @ManyToOne
    @JsonIgnoreProperties({"transactions", "utilisateur"}) // Évite la boucle
    private Portefeuille portefeuille;

    @ManyToOne
    @JsonIgnoreProperties({"cryptoInfos", "transactions"}) // Évite la boucle
    private CryptoMonnaie cryptoMonnaie;

    private Long nombre;

    private Double montantTotal;

    @Enumerated(EnumType.STRING)
    private TypeTransaction typeTransaction;

    private Timestamp date;

    public enum TypeTransaction {
        ACHAT,
        VENTE
    }

    public Transaction() {}

    public Transaction(Long idTransaction, Portefeuille portefeuille, CryptoMonnaie cryptoMonnaie, Long nombre,
            TypeTransaction typeTransaction, Timestamp date, Double montantTotal) {
        this.idTransaction = idTransaction;
        this.portefeuille = portefeuille;
        this.cryptoMonnaie = cryptoMonnaie;
        this.nombre = nombre;
        this.typeTransaction = typeTransaction;
        this.montantTotal = montantTotal;
        this.date = date;
    }

    public Long getIdTransaction() {
        return idTransaction;
    }

    public void setIdTransaction(Long idTransaction) {
        this.idTransaction = idTransaction;
    }

    public Portefeuille getPortefeuille() {
        return portefeuille;
    }

    public void setPortefeuille(Portefeuille portefeuille) {
        this.portefeuille = portefeuille;
    }

    public CryptoMonnaie getCryptoMonnaie() {
        return cryptoMonnaie;
    }

    public void setCryptoMonnaie(CryptoMonnaie cryptoMonnaie) {
        this.cryptoMonnaie = cryptoMonnaie;
    }

    public Long getNombre() {
        return nombre;
    }

    public void setNombre(Long nombre) {
        this.nombre = nombre;
    }

    public TypeTransaction getTypeTransaction() {
        return typeTransaction;
    }

    public void setTypeTransaction(TypeTransaction typeTransaction) {
        this.typeTransaction = typeTransaction;
    }

    public Timestamp getDate() {
        return date;
    }

    public void setDate(Timestamp date) {
        this.date = date;
    }

    public Double getMontantTotal() {
        return montantTotal;
    }

    public void setMontantTotal(Double montantTotal) {
        this.montantTotal = montantTotal;
    }
}