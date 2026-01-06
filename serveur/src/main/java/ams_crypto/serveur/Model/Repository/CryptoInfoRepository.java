package ams_crypto.serveur.Model.Repository;

import org.springframework.data.jpa.repository.JpaRepository;

import ams_crypto.serveur.Model.Entity.CryptoInfo;

public interface CryptoInfoRepository extends JpaRepository<CryptoInfo,Long> {
    
}
