package ams_crypto.serveur.Controller;

import java.sql.Timestamp;
import java.time.Instant;
import java.util.List;

import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import ams_crypto.serveur.Model.Entity.CryptoInfo;
import ams_crypto.serveur.Model.Service.CryptoMonnaieService;
import ams_crypto.serveur.Model.Service.PrevisionService;
import ams_crypto.serveur.Model.DTO.PredictionResult;

@RestController
public class PrevisionController {

    private final CryptoMonnaieService cryptoMonnaieService;
    private final PrevisionService previsionService;

    public PrevisionController(CryptoMonnaieService cryptoMonnaieService, PrevisionService previsionService) {
        this.cryptoMonnaieService = cryptoMonnaieService;
        this.previsionService = previsionService;
    }

    /**
     * Récupère les prévisions pour une crypto donnée.
     * 
     * @param nom Nom de la cryptomonnaie
     * @param smaPeriod Période SMA (défaut: 14)
     * @param emaPeriod Période EMA (défaut: 12)
     * @param horizon Horizon de prévision en heures (défaut: 6)
     * @param dateTimestamp Timestamp de début (optionnel, pour filtrer les données historiques)
     * @return PredictionResultDTO avec toutes les données de prévision
     */
    @GetMapping("/getPrediction/{nom}")
    public PredictionResult getPrediction(
            @PathVariable String nom,
            @RequestParam(required = false, defaultValue = "14") int smaPeriod,
            @RequestParam(required = false, defaultValue = "12") int emaPeriod,
            @RequestParam(required = false, defaultValue = "6") int horizon,
            @RequestParam(required = false) Long dateTimestamp) {
        
        // Validation des paramètres
        smaPeriod = Math.max(3, Math.min(50, smaPeriod));
        emaPeriod = Math.max(3, Math.min(50, emaPeriod));
        horizon = Math.max(1, Math.min(24, horizon));
        
        // Récupérer les données historiques
        List<CryptoInfo> historicalData;
        if (dateTimestamp != null) {
            Instant instant = Instant.ofEpochMilli(dateTimestamp);
            Timestamp ts = Timestamp.from(instant);
            historicalData = cryptoMonnaieService.getCryptoInfosWithDate(nom, ts);
        } else {
            // Par défaut, récupérer les 100 derniers points
            Pageable pageable = PageRequest.of(0, 100);
            historicalData = cryptoMonnaieService.getCryptoInfoByCryptoMonnaieNameWithLimit(nom, pageable);
        }
        
        if (historicalData == null || historicalData.isEmpty()) {
            return PredictionResult.empty();
        }
        
        // Calculer et retourner les prévisions
        return previsionService.calculatePredictions(historicalData, smaPeriod, emaPeriod, horizon);
    }

    /**
     * Endpoint simplifié pour obtenir uniquement la prévision combinée.
     * Utile pour afficher rapidement une prévision sur la page d'accueil.
     */
    @GetMapping("/getQuickPrediction/{nom}")
    public QuickPredictionDTO getQuickPrediction(
            @PathVariable String nom,
            @RequestParam(required = false, defaultValue = "6") int horizon) {
        
        // Récupérer les 50 derniers points pour un calcul rapide
        Pageable pageable = PageRequest.of(0, 50);
        List<CryptoInfo> historicalData = cryptoMonnaieService.getCryptoInfoByCryptoMonnaieNameWithLimit(nom, pageable);
        
        if (historicalData == null || historicalData.isEmpty()) {
            return new QuickPredictionDTO(0, 0, "neutral");
        }
        
        PredictionResult result = previsionService.calculatePredictions(historicalData, 14, 12, horizon);
        
        String trend = result.getCombinedChange() > 2 ? "bullish" 
                     : result.getCombinedChange() < -2 ? "bearish" : "neutral";
        
        return new QuickPredictionDTO(
            result.getCombinedPrediction(),
            result.getCombinedChange(),
            trend
        );
    }

    /**
     * Récupère les prévisions pour plusieurs cryptos en une seule requête.
     */
    @GetMapping("/getPredictionList")
    public List<PredictionResult> getPredictionList(
            @RequestParam List<String> names,
            @RequestParam(required = false, defaultValue = "14") int smaPeriod,
            @RequestParam(required = false, defaultValue = "12") int emaPeriod,
            @RequestParam(required = false, defaultValue = "6") int horizon,
            @RequestParam(required = false) Long dateTimestamp) {
        
        final int finalSmaPeriod = Math.max(3, Math.min(50, smaPeriod));
        final int finalEmaPeriod = Math.max(3, Math.min(50, emaPeriod));
        final int finalHorizon = Math.max(1, Math.min(24, horizon));
        
        return names.stream().map(nom -> {
            List<CryptoInfo> historicalData;
            if (dateTimestamp != null) {
                Instant instant = Instant.ofEpochMilli(dateTimestamp);
                Timestamp ts = Timestamp.from(instant);
                historicalData = cryptoMonnaieService.getCryptoInfosWithDate(nom, ts);
            } else {
                Pageable pageable = PageRequest.of(0, 100);
                historicalData = cryptoMonnaieService.getCryptoInfoByCryptoMonnaieNameWithLimit(nom, pageable);
            }
            
            if (historicalData == null || historicalData.isEmpty()) {
                return PredictionResult.empty();
            }
            
            return previsionService.calculatePredictions(historicalData, finalSmaPeriod, finalEmaPeriod, finalHorizon);
        }).toList();
    }

    // DTO pour les prévisions rapides
    public static class QuickPredictionDTO {
        private double predictedPrice;
        private double changePercent;
        private String trend;

        public QuickPredictionDTO(double predictedPrice, double changePercent, String trend) {
            this.predictedPrice = predictedPrice;
            this.changePercent = changePercent;
            this.trend = trend;
        }

        public double getPredictedPrice() { return predictedPrice; }
        public void setPredictedPrice(double predictedPrice) { this.predictedPrice = predictedPrice; }
        public double getChangePercent() { return changePercent; }
        public void setChangePercent(double changePercent) { this.changePercent = changePercent; }
        public String getTrend() { return trend; }
        public void setTrend(String trend) { this.trend = trend; }
    }
}
