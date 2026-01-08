package ams_crypto.serveur.Controller;

import java.sql.Timestamp;
import java.time.Instant;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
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

    @Autowired
    private CryptoMonnaieService cryptoMonnaieService;

    @Autowired
    private CryptoInfoService cryptoInfoService;
    
    @Autowired
    private AlerteService alerteService;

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
        
        // Créer et sauvegarder les nouvelles infos
        CryptoInfo cryptoInfo = new CryptoInfo(null, priceUSD, stock, volumeEchange, variation, 
            stable, cryptoMonnaie, Timestamp.from(java.time.Instant.now()));
        cryptoInfoService.addCryptoInfo(cryptoInfo);
        
        // ========================================
        // NOUVEAU: Vérifier et déclencher les alertes
        // ========================================
        try {
            List<Notification> triggeredNotifications = alerteService.checkAndTriggerAlertes(
                name, priceUSD, volumeEchange, variation
            );
            
            if (!triggeredNotifications.isEmpty()) {
                return String.format("Crypto added successfully. %d alerte(s) déclenchée(s).", 
                    triggeredNotifications.size());
            }
        } catch (Exception e) {
            // Log l'erreur mais ne pas faire échouer l'ajout de crypto
            System.err.println("Erreur lors de la vérification des alertes: " + e.getMessage());
        }
        
        return "Crypto added successfully";
    }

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

    @GetMapping("/getInfoCryptoList")
    public List<List<CryptoInfo>> getInfoCryptoList(@RequestParam List<String> names, @RequestParam(required = false, defaultValue = "10") int limit) {
        Pageable pageable = PageRequest.of(0, limit);
        return cryptoMonnaieService.getCryptoInfoByNameList(names, pageable);
    }
    

    @GetMapping("/getCryptoNameLimit")
    public List<String> getCryptoNameLimit(@RequestParam(required = false, defaultValue = "5") int limit) {
        Pageable pageable = PageRequest.of(0, limit);
        return cryptoMonnaieService.getAllCryptoNamesWithLimit(pageable);
    }


    @GetMapping("/getAllCryptoNamesAndSymbol")
    public List<List<String>> getAllCryptoName() {
        return cryptoMonnaieService.getAllCryptoNamesAnsSymbols();
    }
    
    
}