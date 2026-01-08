package ams_crypto.serveur.Model.DTO;

public class Transactionrequest {
    private String cryptoMonnaieName;
    private Long nombre;
    private String typeTransaction;
    public Transactionrequest() {
    }
    public Transactionrequest(String cryptoMonnaieName, Long nombre, String typeTransaction) {
        this.cryptoMonnaieName = cryptoMonnaieName;
        this.nombre = nombre;
        this.typeTransaction = typeTransaction;
    }
    public String getCryptoMonnaieName() {
        return cryptoMonnaieName;
    }
    public void setCryptoMonnaieName(String cryptoMonnaieName) {
        this.cryptoMonnaieName = cryptoMonnaieName;
    }
    public Long getNombre() {
        return nombre;
    }
    public void setNombre(Long nombre) {
        this.nombre = nombre;
    }
    public String getTypeTransaction() {
        return typeTransaction;
    }
    public void setTypeTransaction(String typeTransaction) {
        this.typeTransaction = typeTransaction;
    }
}
