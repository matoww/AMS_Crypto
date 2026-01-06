package ams_crypto.serveur.Model.DTO;

import java.util.ArrayList;
import java.util.List;

public class PredictionResult {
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

        public static PredictionResult empty() {
            PredictionResult result = new PredictionResult();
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