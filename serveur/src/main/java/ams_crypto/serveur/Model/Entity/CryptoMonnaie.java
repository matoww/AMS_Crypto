package ams_crypto.serveur.Model.Entity;
import java.util.List;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.Id;
import jakarta.persistence.OneToMany;
import jakarta.persistence.Table;

@Entity
@Table(name = "CryptoMonnaies")
public class CryptoMonnaie {
    @Id
    @GeneratedValue
    private Long idCrypto;
    private String nom;
    private String symbole;
    @OneToMany(mappedBy = "cryptoMonnaie")
    private List<CryptoInfo> cryptoInfos;

    public CryptoMonnaie(){}

    public CryptoMonnaie(String nom, String symbole) {
        this.nom = nom;
        this.symbole = symbole;
    }

    public CryptoMonnaie(Long idCrypto, String nom, String symbole, List<CryptoInfo> cryptoInfos) {
        this.idCrypto = idCrypto;
        this.nom = nom;
        this.symbole = symbole;
        this.cryptoInfos=cryptoInfos;
    }

    public Long getIdCrypto() {
        return idCrypto;
    }
    public void setIdCrypto(Long idCrypto) {
        this.idCrypto = idCrypto;
    }
    public String getNom() {
        return nom;
    }
    public void setNom(String nom) {
        this.nom = nom;
    }
    public String getSymbole() {
        return symbole;
    }
    public void setSymbole(String symbole) {
        this.symbole = symbole;
    }
}
