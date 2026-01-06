package ams_crypto.serveur.Model.Service;

import org.springframework.stereotype.Service;

import ams_crypto.serveur.Model.Entity.CryptoInfo;

import java.util.*;

/**
 * Service de prévision pour les cryptomonnaies.
 * Implémente les modèles : SMA, EMA, Régression Linéaire, RSI, Volatilité, Momentum.
 */
@Service
public class PrevisionService {

    /**
     * Calcule toutes les prévisions pour une crypto donnée.
     * 
     * @param cryptoInfos Liste des CryptoInfo (du plus récent au plus ancien, comme retourné par le repository)
     * @param smaPeriod Période pour la SMA
     * @param emaPeriod Période pour l'EMA
     * @param predictionHorizon Nombre d'heures à prévoir
     * @return PredictionResultDTO contenant toutes les prévisions et indicateurs
     */
    public PredictionResultDTO calculatePredictions(
            List<CryptoInfo> cryptoInfos,
            int smaPeriod, 
            int emaPeriod, 
            int predictionHorizon) {
        
        if (cryptoInfos == null || cryptoInfos.isEmpty()) {
            return PredictionResultDTO.empty();
        }

        // Inverser pour avoir l'ordre chronologique (du plus ancien au plus récent)
        List<CryptoInfo> chronological = new ArrayList<>(cryptoInfos);
        Collections.reverse(chronological);

        // Extraire les prix et timestamps
        List<Double> prices = new ArrayList<>();
        List<Long> timestamps = new ArrayList<>();
        for (CryptoInfo info : chronological) {
            prices.add((double) info.getPrixUSD());
            timestamps.add(info.getTimestamp().getTime());
        }

        PredictionResultDTO result = new PredictionResultDTO();
        
        // Calculs des moyennes mobiles
        result.setSmaData(calculateSMA(prices, smaPeriod));
        result.setEmaData(calculateEMA(prices, emaPeriod));
        
        // Régression linéaire
        RegressionResult regression = calculateLinearRegression(prices);
        result.setRegressionSlope(regression.slope);
        result.setRegressionIntercept(regression.intercept);
        result.setRSquared(regression.rSquared);
        
        // Calcul du nombre de points par heure
        double pointsPerHour = calculatePointsPerHour(timestamps);
        result.setPointsPerHour(pointsPerHour);
        
        // Prévisions futures
        double currentPrice = prices.get(prices.size() - 1);
        result.setCurrentPrice(currentPrice);
        result.setPredictedPrices(generatePredictions(
            prices.size(), regression, currentPrice, predictionHorizon, pointsPerHour));
        
        // Indicateurs techniques
        result.setRsiValue(calculateRSI(prices, 14));
        result.setVolatility(calculateVolatility(prices));
        result.setMomentum(calculateMomentum(prices, 10));
        
        // Valeurs actuelles des moyennes
        List<Double> smaData = result.getSmaData();
        List<Double> emaData = result.getEmaData();
        result.setCurrentSma(getLastNonNull(smaData, currentPrice));
        result.setCurrentEma(getLastNonNull(emaData, currentPrice));
        
        // Signaux
        result.setSmaSignal(calculateSignal(currentPrice, result.getCurrentSma()));
        result.setEmaSignal(calculateSignal(currentPrice, result.getCurrentEma()));
        
        // Prévision combinée
        double regPrediction = calculateRegressionPrediction(
            prices.size(), regression, currentPrice, predictionHorizon, pointsPerHour);
        result.setRegressionPrediction(regPrediction);
        result.setCombinedPrediction(calculateCombinedPrediction(
            result.getCurrentSma(), result.getCurrentEma(), regPrediction));
        result.setCombinedChange(((result.getCombinedPrediction() - currentPrice) / currentPrice) * 100);
        
        return result;
    }

    /**
     * Calcule la Moyenne Mobile Simple (SMA).
     */
    public List<Double> calculateSMA(List<Double> data, int period) {
        List<Double> sma = new ArrayList<>();
        
        for (int i = 0; i < data.size(); i++) {
            if (i < period - 1) {
                sma.add(null);
            } else {
                double sum = 0;
                for (int j = 0; j < period; j++) {
                    sum += data.get(i - j);
                }
                sma.add(sum / period);
            }
        }
        return sma;
    }

    /**
     * Calcule la Moyenne Mobile Exponentielle (EMA).
     */
    public List<Double> calculateEMA(List<Double> data, int period) {
        List<Double> ema = new ArrayList<>();
        double multiplier = 2.0 / (period + 1);
        
        // Première valeur = SMA
        double sum = 0;
        int count = Math.min(period, data.size());
        for (int i = 0; i < count; i++) {
            sum += data.get(i);
        }
        double firstEMA = sum / count;
        
        for (int i = 0; i < data.size(); i++) {
            if (i < period - 1) {
                ema.add(null);
            } else if (i == period - 1) {
                ema.add(firstEMA);
            } else {
                Double prevEMA = ema.get(i - 1);
                if (prevEMA != null) {
                    ema.add((data.get(i) - prevEMA) * multiplier + prevEMA);
                } else {
                    ema.add(null);
                }
            }
        }
        return ema;
    }

    /**
     * Calcule la régression linéaire avec coefficient R².
     */
    public RegressionResult calculateLinearRegression(List<Double> data) {
        int n = data.size();
        if (n == 0) {
            return new RegressionResult(0, 0, 0);
        }

        double sumX = 0, sumY = 0, sumXY = 0, sumX2 = 0;
        
        for (int i = 0; i < n; i++) {
            sumX += i;
            sumY += data.get(i);
            sumXY += i * data.get(i);
            sumX2 += i * i;
        }

        double denominator = n * sumX2 - sumX * sumX;
        if (denominator == 0) {
            return new RegressionResult(0, sumY / n, 0);
        }
        
        double slope = (n * sumXY - sumX * sumY) / denominator;
        double intercept = (sumY - slope * sumX) / n;

        // Calcul du R²
        double yMean = sumY / n;
        double ssTotal = 0, ssResidual = 0;
        for (int i = 0; i < n; i++) {
            double predicted = slope * i + intercept;
            ssTotal += Math.pow(data.get(i) - yMean, 2);
            ssResidual += Math.pow(data.get(i) - predicted, 2);
        }
        double rSquared = ssTotal == 0 ? 0 : Math.max(0, 1 - (ssResidual / ssTotal));

        return new RegressionResult(slope, intercept, rSquared);
    }

    /**
     * Calcule le RSI (Relative Strength Index).
     */
    public double calculateRSI(List<Double> prices, int period) {
        if (prices.size() < 2) return 50.0;
        
        int actualPeriod = Math.min(period, prices.size() - 1);
        if (actualPeriod < 1) return 50.0;
        
        double gains = 0, losses = 0;
        int startIdx = prices.size() - actualPeriod - 1;
        if (startIdx < 0) startIdx = 0;
        
        for (int i = startIdx + 1; i < prices.size(); i++) {
            double change = prices.get(i) - prices.get(i - 1);
            if (change > 0) gains += change;
            else losses -= change;
        }
        
        double avgGain = gains / actualPeriod;
        double avgLoss = losses / actualPeriod;
        
        if (avgLoss == 0) return avgGain == 0 ? 50.0 : 100.0;
        double rs = avgGain / avgLoss;
        return 100 - (100 / (1 + rs));
    }

    /**
     * Calcule la volatilité (écart-type des rendements).
     */
    public double calculateVolatility(List<Double> prices) {
        if (prices.size() < 2) return 0.0;
        
        List<Double> returns = new ArrayList<>();
        for (int i = 1; i < prices.size(); i++) {
            if (prices.get(i - 1) != 0) {
                double ret = (prices.get(i) - prices.get(i - 1)) / prices.get(i - 1) * 100;
                returns.add(ret);
            }
        }
        
        if (returns.isEmpty()) return 0.0;
        
        double mean = returns.stream().mapToDouble(Double::doubleValue).average().orElse(0);
        double variance = returns.stream()
            .mapToDouble(r -> Math.pow(r - mean, 2))
            .average()
            .orElse(0);
        
        return Math.sqrt(variance);
    }

    /**
     * Calcule le Momentum.
     */
    public double calculateMomentum(List<Double> prices, int period) {
        if (prices.size() < 2) return 0.0;
        
        int actualPeriod = Math.min(period, prices.size() - 1);
        if (actualPeriod < 1) return 0.0;
        
        double current = prices.get(prices.size() - 1);
        double past = prices.get(prices.size() - 1 - actualPeriod);
        
        if (past == 0) return 0.0;
        return ((current - past) / past) * 100;
    }

    /**
     * Calcule le nombre de points de données par heure.
     */
    private double calculatePointsPerHour(List<Long> timestamps) {
        if (timestamps.size() < 2) return 1.0;
        
        long first = timestamps.get(0);
        long last = timestamps.get(timestamps.size() - 1);
        double hoursDiff = (last - first) / (1000.0 * 60 * 60);
        
        if (hoursDiff <= 0) return 1.0;
        return Math.max(1, timestamps.size() / hoursDiff);
    }

    /**
     * Génère les prévisions futures basées sur la régression.
     */
    private List<Double> generatePredictions(int dataSize, RegressionResult regression, 
            double currentPrice, int horizon, double pointsPerHour) {
        
        List<Double> predictions = new ArrayList<>();
        double maxChange = currentPrice * 0.5; // Limite à ±50%
        
        for (int i = 1; i <= horizon; i++) {
            double futurePoint = dataSize + (i * pointsPerHour);
            double prediction = regression.slope * futurePoint + regression.intercept;
            // Limiter les prévisions aberrantes
            prediction = Math.max(currentPrice - maxChange, 
                         Math.min(currentPrice + maxChange, prediction));
            predictions.add(prediction);
        }
        return predictions;
    }

    /**
     * Calcule la prévision par régression pour l'horizon donné.
     */
    private double calculateRegressionPrediction(int dataSize, RegressionResult regression,
            double currentPrice, int horizon, double pointsPerHour) {
        
        double futurePoints = horizon * pointsPerHour;
        double prediction = regression.slope * (dataSize + futurePoints) + regression.intercept;
        double maxChange = currentPrice * 0.5;
        return Math.max(currentPrice - maxChange, Math.min(currentPrice + maxChange, prediction));
    }

    /**
     * Calcule la prévision combinée (pondérée).
     */
    private double calculateCombinedPrediction(double sma, double ema, double regression) {
        // Pondération: EMA (40%), SMA (30%), Régression (30%)
        return (ema * 0.4) + (sma * 0.3) + (regression * 0.3);
    }

    /**
     * Détermine le signal (haussier/baissier/neutre).
     */
    private String calculateSignal(double price, double average) {
        if (price > average * 1.02) return "bullish";
        if (price < average * 0.98) return "bearish";
        return "neutral";
    }

    /**
     * Récupère la dernière valeur non-null d'une liste.
     */
    private double getLastNonNull(List<Double> list, double defaultValue) {
        for (int i = list.size() - 1; i >= 0; i--) {
            if (list.get(i) != null) return list.get(i);
        }
        return defaultValue;
    }

    // Classe interne pour le résultat de régression
    public static class RegressionResult {
        public final double slope;
        public final double intercept;
        public final double rSquared;

        public RegressionResult(double slope, double intercept, double rSquared) {
            this.slope = slope;
            this.intercept = intercept;
            this.rSquared = rSquared;
        }
    }

    // DTO interne pour les résultats de prévision
    public static class PredictionResultDTO {
        private List<Double> smaData = new ArrayList<>();
        private List<Double> emaData = new ArrayList<>();
        private double currentPrice;
        private double currentSma;
        private double currentEma;
        private double regressionSlope;
        private double regressionIntercept;
        private double rSquared;
        private double regressionPrediction;
        private List<Double> predictedPrices = new ArrayList<>();
        private double combinedPrediction;
        private double combinedChange;
        private double rsiValue;
        private double volatility;
        private double momentum;
        private String smaSignal;
        private String emaSignal;
        private double pointsPerHour;

        public static PredictionResultDTO empty() {
            PredictionResultDTO result = new PredictionResultDTO();
            result.setRsiValue(50.0);
            result.setSmaSignal("neutral");
            result.setEmaSignal("neutral");
            return result;
        }

        // Getters et Setters
        public List<Double> getSmaData() { return smaData; }
        public void setSmaData(List<Double> smaData) { this.smaData = smaData; }
        public List<Double> getEmaData() { return emaData; }
        public void setEmaData(List<Double> emaData) { this.emaData = emaData; }
        public double getCurrentPrice() { return currentPrice; }
        public void setCurrentPrice(double currentPrice) { this.currentPrice = currentPrice; }
        public double getCurrentSma() { return currentSma; }
        public void setCurrentSma(double currentSma) { this.currentSma = currentSma; }
        public double getCurrentEma() { return currentEma; }
        public void setCurrentEma(double currentEma) { this.currentEma = currentEma; }
        public double getRegressionSlope() { return regressionSlope; }
        public void setRegressionSlope(double regressionSlope) { this.regressionSlope = regressionSlope; }
        public double getRegressionIntercept() { return regressionIntercept; }
        public void setRegressionIntercept(double regressionIntercept) { this.regressionIntercept = regressionIntercept; }
        public double getRSquared() { return rSquared; }
        public void setRSquared(double rSquared) { this.rSquared = rSquared; }
        public double getRegressionPrediction() { return regressionPrediction; }
        public void setRegressionPrediction(double regressionPrediction) { this.regressionPrediction = regressionPrediction; }
        public List<Double> getPredictedPrices() { return predictedPrices; }
        public void setPredictedPrices(List<Double> predictedPrices) { this.predictedPrices = predictedPrices; }
        public double getCombinedPrediction() { return combinedPrediction; }
        public void setCombinedPrediction(double combinedPrediction) { this.combinedPrediction = combinedPrediction; }
        public double getCombinedChange() { return combinedChange; }
        public void setCombinedChange(double combinedChange) { this.combinedChange = combinedChange; }
        public double getRsiValue() { return rsiValue; }
        public void setRsiValue(double rsiValue) { this.rsiValue = rsiValue; }
        public double getVolatility() { return volatility; }
        public void setVolatility(double volatility) { this.volatility = volatility; }
        public double getMomentum() { return momentum; }
        public void setMomentum(double momentum) { this.momentum = momentum; }
        public String getSmaSignal() { return smaSignal; }
        public void setSmaSignal(String smaSignal) { this.smaSignal = smaSignal; }
        public String getEmaSignal() { return emaSignal; }
        public void setEmaSignal(String emaSignal) { this.emaSignal = emaSignal; }
        public double getPointsPerHour() { return pointsPerHour; }
        public void setPointsPerHour(double pointsPerHour) { this.pointsPerHour = pointsPerHour; }
    }
}