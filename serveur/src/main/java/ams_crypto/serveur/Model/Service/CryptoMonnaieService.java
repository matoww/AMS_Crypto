package ams_crypto.serveur.Model.Service;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import ams_crypto.serveur.Model.Entity.CryptoInfo;
import ams_crypto.serveur.Model.Entity.CryptoMonnaie;
import ams_crypto.serveur.Model.Repository.CryptoMonnaieRepository;

@Service
public class CryptoMonnaieService {
    @Autowired
    private CryptoMonnaieRepository cryptoMonnaieRepository;

    public List<String> getAllCryptoNames(){
        return cryptoMonnaieRepository.findAllNames();
    }

    public CryptoMonnaie addCryptoMonnaie(String name, String symbol){
        return cryptoMonnaieRepository.save(new CryptoMonnaie(name, symbol));
    }

    public CryptoMonnaie getCryptoMonnaieByName(String name){
        return cryptoMonnaieRepository.findByName(name);
    }

    public List<CryptoInfo> getCryptoInfoByCryptoMonnaieNameWithLimit(String nom, Pageable limit){
        return cryptoMonnaieRepository.findInfoByCryptoMonnaieNameWithLimit(nom, limit);
    }

    public List<CryptoInfo> getCryptoInfoByCryptoMonnaieName(String nom){
        return cryptoMonnaieRepository.findInfoByCryptoMonnaieName(nom);
    }

    public List<String> getAllCryptoNamesWithLimit(Pageable limit){
        return cryptoMonnaieRepository.findAllNamesWithLimit(limit);
    }

    public List<List<CryptoInfo>> getCryptoInfoByNameList(List<String> names, Pageable limit){
        return names.stream().map(name -> cryptoMonnaieRepository.findInfoByCryptoMonnaieNameWithLimit(name, limit)).toList();
    }
}
