package ams_crypto.serveur.Model.Repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import ams_crypto.serveur.Model.Entity.CryptoInfo;

public interface CryptoInfoRepository extends JpaRepository<CryptoInfo,Long> {
    @Query("SELECT c.cryptoMonnaie.cryptoInfos from CryptoInfo c JOIN c.cryptoMonnaie WHERE c.cryptoMonnaie.nom = :nom")
    public List<CryptoInfo> findByCryptoMonnaieName(String nom);
}
