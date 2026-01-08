package ams_crypto.serveur.Model.Entity.Specific_key;

import java.io.Serializable;
import java.util.Objects;

import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;

@Embeddable
public class ActifKey implements Serializable{
    
    @Column(name = "id_portefeuille")
    private Long portefeuilleId;

    @Column(name = "id_crypto")
    private Long idCrypto;

    public ActifKey() {}

    public ActifKey(Long portefeuilleId, Long idCrypto) {
        this.portefeuilleId = portefeuilleId;
        this.idCrypto = idCrypto;
    }

    // hashCode et equals sont OBLIGATOIRES pour une clé composée
    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        ActifKey actifKey = (ActifKey) o;
        return Objects.equals(portefeuilleId, actifKey.portefeuilleId) && 
               Objects.equals(idCrypto, actifKey.idCrypto);
    }

    @Override
    public int hashCode() {
        return Objects.hash(portefeuilleId, idCrypto);
    }

    
}
