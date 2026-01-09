package ams_crypto.serveur.Controller;

import ams_crypto.serveur.Model.DTO.PredictionResult;
import ams_crypto.serveur.Model.Entity.CryptoInfo;
import ams_crypto.serveur.Model.Service.CryptoMonnaieService;
import ams_crypto.serveur.Model.Service.PrevisionService;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.data.domain.Pageable;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.AuthorityUtils;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;

import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.when;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.authentication;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(PrevisionController.class)
public class PrevisionControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private CryptoMonnaieService cryptoMonnaieService;

    @MockitoBean
    private PrevisionService previsionService;

    private UsernamePasswordAuthenticationToken mockAuth() {
        return new UsernamePasswordAuthenticationToken(1L, null, AuthorityUtils.createAuthorityList("ROLE_USER"));
    }

    @Test
    @DisplayName("GET /getPrediction/{nom} - Succès avec calcul complet")
    void testGetPrediction_Success() throws Exception {
        List<CryptoInfo> mockHistory = Arrays.asList(new CryptoInfo());
        PredictionResult mockResult = new PredictionResult();

        when(cryptoMonnaieService.getCryptoInfoByCryptoMonnaieNameWithLimit(eq("Bitcoin"), any(Pageable.class)))
                .thenReturn(mockHistory);
        when(previsionService.calculatePredictions(eq(mockHistory), anyInt(), anyInt(), anyInt()))
                .thenReturn(mockResult);

        mockMvc.perform(get("/getPrediction/Bitcoin")
                .with(authentication(mockAuth()))
                .param("smaPeriod", "14")
                .param("emaPeriod", "12")
                .param("horizon", "6"))
                .andExpect(status().isOk());
    }

    @Test
    @DisplayName("GET /getPrediction/{nom} - Retourne vide si pas de données historiques")
    void testGetPrediction_Empty() throws Exception {
        when(cryptoMonnaieService.getCryptoInfoByCryptoMonnaieNameWithLimit(eq("Inconnue"), any(Pageable.class)))
                .thenReturn(Collections.emptyList());

        mockMvc.perform(get("/getPrediction/Inconnue")
                .with(authentication(mockAuth())))
                .andExpect(status().isOk());
    }

    @Test
    @DisplayName("GET /getQuickPrediction/{nom} - Succès de la prévision rapide")
    void testGetQuickPrediction_Success() throws Exception {
        List<CryptoInfo> mockHistory = Arrays.asList(new CryptoInfo());
        PredictionResult mockResult = new PredictionResult();
        mockResult.setCombinedChange(5.0); 
        mockResult.setCombinedPrediction(50000.0);

        when(cryptoMonnaieService.getCryptoInfoByCryptoMonnaieNameWithLimit(eq("Bitcoin"), any(Pageable.class)))
                .thenReturn(mockHistory);
        when(previsionService.calculatePredictions(eq(mockHistory), anyInt(), anyInt(), anyInt()))
                .thenReturn(mockResult);

        mockMvc.perform(get("/getQuickPrediction/Bitcoin")
                .with(authentication(mockAuth()))
                .param("horizon", "6"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.predictedPrice").value(50000.0))
                .andExpect(jsonPath("$.trend").value("bullish"));
    }

    @Test
    @DisplayName("GET /getPredictionList - Récupérer des prévisions pour plusieurs cryptos")
    void testGetPredictionList() throws Exception {
        List<CryptoInfo> mockHistory = Arrays.asList(new CryptoInfo());
        when(cryptoMonnaieService.getCryptoInfoByCryptoMonnaieNameWithLimit(anyString(), any(Pageable.class)))
                .thenReturn(mockHistory);
        when(previsionService.calculatePredictions(anyList(), anyInt(), anyInt(), anyInt()))
                .thenReturn(new PredictionResult());

        mockMvc.perform(get("/getPredictionList")
                .with(authentication(mockAuth()))
                .param("names", "Bitcoin", "Ethereum")
                .param("horizon", "12"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(2));
    }
}