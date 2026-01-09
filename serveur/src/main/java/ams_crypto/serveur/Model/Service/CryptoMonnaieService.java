package ams_crypto.serveur.Model.Service;

import java.sql.Timestamp;
import java.util.List;

import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import ams_crypto.serveur.Model.Entity.CryptoInfo;
import ams_crypto.serveur.Model.Entity.CryptoMonnaie;
import ams_crypto.serveur.Model.Repository.CryptoMonnaieRepository;

@Service
public class CryptoMonnaieService {

    private final CryptoMonnaieRepository cryptoMonnaieRepository;

    public CryptoMonnaieService(CryptoMonnaieRepository cryptoMonnaieRepository) {
        this.cryptoMonnaieRepository = cryptoMonnaieRepository;
    }

    /**
     * Récupère tous les noms de cryptos
     */
    public List<String> getAllCryptoNames(){
        return cryptoMonnaieRepository.findAllNames();
    }

    /**
     * Récupère tous les noms et symboles de cryptos
     */
    public List<List<String>> getAllCryptoNamesAnsSymbols(){
        return cryptoMonnaieRepository.findAllNamesAndSymbols();
    }

    /**
     * Ajoute une nouvelle crypto monnaie
     */
    public CryptoMonnaie addCryptoMonnaie(String name, String symbol){
        return cryptoMonnaieRepository.save(new CryptoMonnaie(name, symbol));
    }

    /**
     * Récupère une crypto monnaie par son nom
     */
    public CryptoMonnaie getCryptoMonnaieByName(String name){
        return cryptoMonnaieRepository.findByName(name);
    }

    /**
     * Récupère les informations d'une crypto par son nom avec une limite
     */
    public List<CryptoInfo> getCryptoInfoByCryptoMonnaieNameWithLimit(String nom, Pageable limit){
        return cryptoMonnaieRepository.findInfoByCryptoMonnaieNameWithLimit(nom, limit);
    }

    /**
     * Récupère les informations d'une crypto par son nom
     */
    public List<CryptoInfo> getCryptoInfoByCryptoMonnaieName(String nom){
        return cryptoMonnaieRepository.findInfoByCryptoMonnaieName(nom);
    }

    /**
     * Récupère une liste de noms de cryptos avec une limite
     */
    public List<String> getAllCryptoNamesWithLimit(Pageable limit){
        return cryptoMonnaieRepository.findAllNamesWithLimit(limit);
    }

    /**
     * Récupère les informations récupéré après une date spécifique d'une crypto par son nom
     */
    public List<CryptoInfo> getCryptoInfosWithDate(String nom,Timestamp timestamp){
        return cryptoMonnaieRepository.findInfoByCryptoMonnaieNameWithDate(nom,timestamp);
    }

    /**
     * Récupère les informations de plusieurs cryptos par liste de noms
     */
    public List<List<CryptoInfo>> getCryptoInfoByNameList(List<String> names, Pageable limit){
        return names.stream().map(name -> cryptoMonnaieRepository.findInfoByCryptoMonnaieNameWithLimit(name, limit)).toList();
    }

    /**
     * Récupère les informations de plusieurs cryptos par liste de noms après une date spécifique
     */
    public List<List<CryptoInfo>> getCryptoInfoByNameListDate(List<String> names, Timestamp timestamp){
        return names.stream().map(name -> cryptoMonnaieRepository.findInfoByCryptoMonnaieNameWithDate(name, timestamp)).toList();
    }
}
