package ams_crypto.serveur.Model.Entity;

import java.sql.Timestamp;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.Id;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;

@Entity
@Table(name = "CryptoInfos")
public class CryptoInfo {
    @Id
    @GeneratedValue
    private Long idInfo;
    private float prixUSD;
    private float stock;
    private float volumeEchange;
    private float variation;
    private float stable;
    private Timestamp timestamp;

    @ManyToOne
    @JsonIgnoreProperties({"cryptoInfos", "transactions"}) // Inclut la crypto mais sans ses listes
    private CryptoMonnaie cryptoMonnaie;

    public CryptoInfo() {}

    public CryptoInfo(Long idInfo, float prixUSD, float stock, float volumeEchange, float variation, float stable,
            CryptoMonnaie cryptoMonnaie, Timestamp timestamp) {
        this.idInfo = idInfo;
        this.prixUSD = prixUSD;
        this.stock = stock;
        this.volumeEchange = volumeEchange;
        this.variation = variation;
        this.stable = stable;
        this.cryptoMonnaie = cryptoMonnaie;
        this.timestamp = timestamp;
    }

    public Long getIdInfo() {
        return idInfo;
    }

    public void setIdInfo(Long idInfo) {
        this.idInfo = idInfo;
    }

    public float getPrixUSD() {
        return prixUSD;
    }

    public void setPrixUSD(float prixUSD) {
        this.prixUSD = prixUSD;
    }

    public float getStock() {
        return stock;
    }

    public void setStock(float stock) {
        this.stock = stock;
    }

    public float getVolumeEchange() {
        return volumeEchange;
    }

    public void setVolumeEchange(float volumeEchange) {
        this.volumeEchange = volumeEchange;
    }

    public float getVariation() {
        return variation;
    }

    public void setVariation(float variation) {
        this.variation = variation;
    }

    public float getStable() {
        return stable;
    }

    public void setStable(float stable) {
        this.stable = stable;
    }

    public CryptoMonnaie getCryptoMonnaie() {
        return cryptoMonnaie;
    }

    public void setCryptoMonnaie(CryptoMonnaie cryptoMonnaie) {
        this.cryptoMonnaie = cryptoMonnaie;
    }

    public Timestamp getTimestamp() {
        return timestamp;
    }

    public void setTimestamp(Timestamp timestamp) {
        this.timestamp = timestamp;
    }
}