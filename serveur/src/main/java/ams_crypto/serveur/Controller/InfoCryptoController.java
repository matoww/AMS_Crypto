package ams_crypto.serveur.Controller;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import ams_crypto.serveur.Model.Entity.CryptoInfo;
import ams_crypto.serveur.Model.Entity.CryptoMonnaie;
import ams_crypto.serveur.Model.Service.CryptoInfoService;
import ams_crypto.serveur.Model.Service.CryptoMonnaieService;
@RestController
public class InfoCryptoController {

    @Autowired
    private CryptoMonnaieService cryptoMonnaieService;

    @Autowired
    private CryptoInfoService cryptoInfoService;

    @PostMapping("/addCrypto")
    public String addCrypto(@RequestParam String name, @RequestParam String symbol, @RequestParam float priceUSD, @RequestParam float stock,
            @RequestParam float volumeEchange, @RequestParam float variation, @RequestParam float stable) {
        
        List<String> cryptos=cryptoMonnaieService.getAllCryptoNames();
        if(!cryptos.contains(name)){
            CryptoMonnaie cryptoMonnaie = cryptoMonnaieService.addCryptoMonnaie(name, symbol);
            CryptoInfo cryptoInfo=new CryptoInfo(null, priceUSD, stock, volumeEchange, variation, stable, cryptoMonnaie);
            cryptoInfoService.addCryptoInfo(cryptoInfo);
        }
        else {
            CryptoMonnaie cryptoMonnaie=cryptoMonnaieService.getCryptoMonnaieByName(name);
            CryptoInfo cryptoInfo=new CryptoInfo(null, priceUSD, stock, volumeEchange, variation, stable, cryptoMonnaie);
            cryptoInfoService.addCryptoInfo(cryptoInfo);
        }
        return "Crypto added successfully";
    }
}