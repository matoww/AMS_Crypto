package ams_crypto.serveur.Model.Entity;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

import ams_crypto.serveur.Model.Entity.Specific_key.ActifKey;
import jakarta.persistence.EmbeddedId;
import jakarta.persistence.Entity;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.MapsId;

@Entity
public class Actif {

    @EmbeddedId
    private ActifKey actifId = new ActifKey();

    @ManyToOne
    @MapsId("portefeuilleId")
    @JoinColumn(name = "id_portefeuille")
    @JsonIgnoreProperties({"transactions", "utilisateur"})
    private Portefeuille portefeuille;

    @ManyToOne
    @MapsId("idCrypto")
    @JoinColumn(name = "id_crypto")
    @JsonIgnoreProperties({"cryptoInfos", "transactions"})
    private CryptoMonnaie crypto;

    private Long possede;

    public Actif(ActifKey actifId, Long possede) {
        this.actifId = actifId;
        this.possede = possede;
    }

    public Actif() {}

    public ActifKey getActifId() {
        return actifId;
    }

    public void setActifId(ActifKey actifId) {
        this.actifId = actifId;
    }

    public Long getPossede() {
        return possede;
    }

    public void setPossede(Long possede) {
        this.possede = possede;
    }

    public Portefeuille getPortefeuille() {
        return portefeuille;
    }

    public void setPortefeuille(Portefeuille portefeuille) {
        this.portefeuille = portefeuille;
    }

    public CryptoMonnaie getCrypto() {
        return crypto;
    }

    public void setCrypto(CryptoMonnaie crypto) {
        this.crypto = crypto;
    }
}