package ams_crypto.serveur.Model.Service;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import ams_crypto.serveur.Model.Entity.CryptoInfo;
import ams_crypto.serveur.Model.Repository.CryptoInfoRepository;

@Service
public class CryptoInfoService {
    
    @Autowired
    private CryptoInfoRepository cryptoInfoRepository;

    public List<CryptoInfo> getCryptoInfoByCryptoMonnaieName(String nom){
        return cryptoInfoRepository.findByCryptoMonnaieName(nom);
    }

    public CryptoInfo addCryptoInfo(CryptoInfo cryptoInfo){
        return cryptoInfoRepository.save(cryptoInfo);
    }
}