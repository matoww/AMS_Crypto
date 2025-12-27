package ams_crypto.serveur.Model.Service;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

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
}
