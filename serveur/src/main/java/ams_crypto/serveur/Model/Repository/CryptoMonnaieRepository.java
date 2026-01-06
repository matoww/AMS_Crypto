package ams_crypto.serveur.Model.Repository;

import java.sql.Timestamp;
import java.util.List;

import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import ams_crypto.serveur.Model.Entity.CryptoInfo;
import ams_crypto.serveur.Model.Entity.CryptoMonnaie;

@Repository
public interface CryptoMonnaieRepository extends JpaRepository<CryptoMonnaie,Long>{
    @Query("SELECT c.nom from CryptoMonnaie c")
    public List<String> findAllNames();

    @Query("SELECT c.nom, c.symbole from CryptoMonnaie c")
    public List<List<String>> findAllNamesAndSymbols();

    @Query("SELECT c.nom from CryptoMonnaie c")
    public List<String> findAllNamesWithLimit(Pageable limit);

    @Query("SELECT c from CryptoMonnaie c WHERE c.nom = :name")
    public CryptoMonnaie findByName(String name);


    @Query("SELECT c.cryptoInfos from CryptoMonnaie c JOIN c.cryptoInfos i WHERE c.nom = :nom order by i.timestamp DESC")
    public List<CryptoInfo> findInfoByCryptoMonnaieName(String nom);

    @Query("SELECT c.cryptoInfos from CryptoMonnaie c JOIN c.cryptoInfos i WHERE c.nom = :nom order by i.timestamp DESC")
    public List<CryptoInfo> findInfoByCryptoMonnaieNameWithLimit(String nom, Pageable limit);

    @Query("SELECT c.cryptoInfos from CryptoMonnaie c JOIN c.cryptoInfos i WHERE c.nom = :nom and i.timestamp>:timestamp order by i.timestamp DESC")
    public List<CryptoInfo> findInfoByCryptoMonnaieNameWithDate(String nom, Timestamp timestamp);
}
