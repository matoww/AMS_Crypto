package ams_crypto.serveur.Model.DTO;

import ams_crypto.serveur.Model.Entity.CryptoMonnaie;

public class ActifByPortefeuille {
    private CryptoMonnaie cryptoMonnaie;
    private Long nombre;

    public ActifByPortefeuille(CryptoMonnaie cryptoMonnaie, Long nombre) {
        this.cryptoMonnaie = cryptoMonnaie;
        this.nombre = nombre;
    }

    public CryptoMonnaie getCryptoMonnaie() {
        return cryptoMonnaie;
    }

    public Long getNombre() {
        return nombre;
    }
}
