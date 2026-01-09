package ams_crypto.serveur.Controller;

import java.sql.Timestamp;
import java.time.Instant;
import java.util.List;

import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.PageRequest;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import ams_crypto.serveur.Model.Entity.CryptoInfo;
import ams_crypto.serveur.Model.Entity.CryptoMonnaie;
import ams_crypto.serveur.Model.Entity.Notification;
import ams_crypto.serveur.Model.Service.AlerteService;
import ams_crypto.serveur.Model.Service.CryptoInfoService;
import ams_crypto.serveur.Model.Service.CryptoMonnaieService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

@RestController
public class InfoCryptoController {

    private final CryptoMonnaieService cryptoMonnaieService;
    private final CryptoInfoService cryptoInfoService;
    private final AlerteService alerteService;

    public InfoCryptoController(CryptoMonnaieService cryptoMonnaieService, CryptoInfoService cryptoInfoService, AlerteService alerteService) {
        this.cryptoMonnaieService = cryptoMonnaieService;
        this.cryptoInfoService = cryptoInfoService;
        this.alerteService = alerteService;
    }

    /**
     * Ajoute ou met à jour les informations d'une crypto
     * ET vérifie/déclenche les alertes correspondantes
     */
    @PostMapping("/addCrypto")
    public String addCrypto(@RequestParam String name, @RequestParam String symbol, @RequestParam float priceUSD, @RequestParam float stock,
            @RequestParam float volumeEchange, @RequestParam float variation, @RequestParam float stable) {
        
        List<String> cryptos = cryptoMonnaieService.getAllCryptoNames();
        CryptoMonnaie cryptoMonnaie;
        
        if (!cryptos.contains(name)) {
            cryptoMonnaie = cryptoMonnaieService.addCryptoMonnaie(name, symbol);
        } else {
            cryptoMonnaie = cryptoMonnaieService.getCryptoMonnaieByName(name);
        }
        
        CryptoInfo cryptoInfo = new CryptoInfo(null, priceUSD, stock, volumeEchange, variation, 
            stable, cryptoMonnaie, Timestamp.from(java.time.Instant.now()));
        cryptoInfoService.addCryptoInfo(cryptoInfo);

        try {
            List<Notification> triggeredNotifications = alerteService.checkAndTriggerAlertes(
                name, priceUSD, volumeEchange, variation
            );
            
            if (!triggeredNotifications.isEmpty()) {
                return String.format("Crypto added successfully. %d alerte(s) déclenchée(s).", 
                    triggeredNotifications.size());
            }
        } catch (Exception e) {
            System.err.println("Erreur lors de la vérification des alertes: " + e.getMessage());
        }
        
        return "Crypto added successfully";
    }

    /**
     * Récupère les informations d'une crypto avec une limite ou une date spécifique
     * GET /getInfoCrypto/{nom}
     */
    @GetMapping("/getInfoCrypto/{nom}")
    public List<CryptoInfo> getInfoCrypto(@PathVariable String nom, 
        @RequestParam(required = false, defaultValue = "10") int limit,
        @RequestParam(required = false) Long dateTimestamp) {
        if (dateTimestamp == null) {
            Pageable pageable = PageRequest.of(0, limit);
            return cryptoMonnaieService.getCryptoInfoByCryptoMonnaieNameWithLimit(nom, pageable);
        } else {
            Instant instant = Instant.ofEpochMilli(dateTimestamp);
            Timestamp ts = Timestamp.from(instant);
            return cryptoMonnaieService.getCryptoInfosWithDate(nom, ts);
        }
    }

    /**
     * Récupère les informations de plusieurs cryptos par liste de noms
     * GET /getInfoCryptoList
     */
    @GetMapping("/getInfoCryptoList")
    public List<List<CryptoInfo>> getInfoCryptoList(@RequestParam List<String> names, @RequestParam(required = false, defaultValue = "10") int limit) {
        Pageable pageable = PageRequest.of(0, limit);
        return cryptoMonnaieService.getCryptoInfoByNameList(names, pageable);
    }
    
    /**
     * Récupère une liste de noms de cryptos avec une limite
     * GET /getCryptoNameLimit
     */
    @GetMapping("/getCryptoNameLimit")
    public List<String> getCryptoNameLimit(@RequestParam(required = false, defaultValue = "5") int limit) {
        Pageable pageable = PageRequest.of(0, limit);
        return cryptoMonnaieService.getAllCryptoNamesWithLimit(pageable);
    }

    /**
     * Récupère la liste de tous les noms et symboles de cryptos
     * GET /getAllCryptoNamesAndSymbol
     */
    @GetMapping("/getAllCryptoNamesAndSymbol")
    public List<List<String>> getAllCryptoName() {
        return cryptoMonnaieService.getAllCryptoNamesAnsSymbols();
    }
}