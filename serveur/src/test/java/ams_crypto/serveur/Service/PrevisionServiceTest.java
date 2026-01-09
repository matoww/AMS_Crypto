package ams_crypto.serveur.Service;

import ams_crypto.serveur.Model.DTO.PredictionResult;
import ams_crypto.serveur.Model.Entity.CryptoInfo;
import ams_crypto.serveur.Model.Entity.CryptoMonnaie;
import ams_crypto.serveur.Model.Service.PrevisionService;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.junit.jupiter.MockitoExtension;

import java.sql.Timestamp;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

@ExtendWith(MockitoExtension.class)
public class PrevisionServiceTest {

    @InjectMocks
    private PrevisionService previsionService;

    private List<Double> testPrices;

    @BeforeEach
    void setUp() {
        testPrices = Arrays.asList(10.0, 12.0, 15.0, 14.0, 18.0, 20.0, 22.0);
    }

    @Test
    @DisplayName("SMA - Calcul correct de la moyenne mobile simple")
    void testCalculateSMA() {
        int period = 3;
        List<Double> sma = previsionService.calculateSMA(testPrices, period);

        assertNull(sma.get(0));
        assertNull(sma.get(1));
        assertEquals(12.33, sma.get(2), 0.01);
        assertEquals(13.66, sma.get(3), 0.01);
    }

    @Test
    @DisplayName("EMA - Calcul correct avec lissage exponentiel")
    void testCalculateEMA() {
        int period = 3;
        List<Double> ema = previsionService.calculateEMA(testPrices, period);

        assertNull(ema.get(0));
        assertNull(ema.get(1));
        assertEquals(12.33, ema.get(2), 0.01);
        assertNotNull(ema.get(3));
        assertTrue(ema.get(6) > ema.get(2));
    }

    @Test
    @DisplayName("Régression Linéaire - Calcul de la pente et du coefficient R²")
    void testCalculateLinearRegression() {
        List<Double> linearData = Arrays.asList(10.0, 12.0, 14.0, 16.0, 18.0);
        
        PrevisionService.RegressionResult result = previsionService.calculateLinearRegression(linearData);

        assertEquals(2.0, result.slope, 0.001);
        assertEquals(10.0, result.intercept, 0.001);
        assertEquals(1.0, result.rSquared, 0.001);
    }

    @Test
    @DisplayName("RSI - Détection des zones de surachat/survente")
    void testCalculateRSI() {
        List<Double> bullishPrices = Arrays.asList(10.0, 20.0, 30.0, 40.0, 50.0);
        double rsi = previsionService.calculateRSI(bullishPrices, 14);
        assertTrue(rsi > 70.0);

        List<Double> flatPrices = Arrays.asList(10.0, 10.0, 10.0, 10.0);
        assertEquals(50.0, previsionService.calculateRSI(flatPrices, 14));
    }

    @Test
    @DisplayName("Volatilité - Calcul de l'écart-type des rendements")
    void testCalculateVolatility() {
        List<Double> stablePrices = Arrays.asList(100.0, 100.1, 100.0, 100.1);
        double lowVol = previsionService.calculateVolatility(stablePrices);

        List<Double> volatilePrices = Arrays.asList(100.0, 150.0, 50.0, 200.0);
        double highVol = previsionService.calculateVolatility(volatilePrices);

        assertTrue(highVol > lowVol);
    }

    @Test
    @DisplayName("Orchestrateur - calculatePredictions avec données réelles")
    void testCalculatePredictionsMain() {
        List<CryptoInfo> infos = new ArrayList<>();
        CryptoMonnaie btc = new CryptoMonnaie("Bitcoin", "BTC");
        
        for (int i = 0; i < 20; i++) {
            CryptoInfo info = new CryptoInfo();
            info.setPrixUSD(1000f + (i * 10));
            info.setTimestamp(new Timestamp(System.currentTimeMillis() - (i * 3600000)));
            info.setCryptoMonnaie(btc);
            infos.add(info);
        }

        PredictionResult result = previsionService.calculatePredictions(infos, 14, 12, 6);

        assertNotNull(result);
        assertEquals(1000.0, result.getCurrentPrice(), 190.0); 
        assertFalse(result.getPredictedPrices().isEmpty());
        assertEquals(6, result.getPredictedPrices().size()); 
        assertTrue(result.getCombinedPrediction() > 0);
        assertNotNull(result.getSmaSignal());
    }

    @Test
    @DisplayName("Edge Case - Gestion des listes vides")
    void testEmptyData() {
        PredictionResult result = previsionService.calculatePredictions(new ArrayList<>(), 14, 12, 6);
        assertNotNull(result);
        assertEquals(0, result.getCurrentPrice());
    }
}