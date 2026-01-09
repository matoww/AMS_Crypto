package ams_crypto.serveur.Model.Service;

import org.springframework.stereotype.Service;

import ams_crypto.serveur.Model.Entity.CryptoInfo;
import ams_crypto.serveur.Model.Repository.CryptoInfoRepository;

@Service
public class CryptoInfoService {
    
    private CryptoInfoRepository cryptoInfoRepository;

    public CryptoInfoService(CryptoInfoRepository cryptoInfoRepository) {
        this.cryptoInfoRepository = cryptoInfoRepository;
    }

    /**
     * Ajoute une nouvelle information de crypto
     */
    public CryptoInfo addCryptoInfo(CryptoInfo cryptoInfo){
        return cryptoInfoRepository.save(cryptoInfo);
    }
}