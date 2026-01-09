package ams_crypto.serveur.Controller;

import ams_crypto.serveur.Model.Entity.CryptoInfo;
import ams_crypto.serveur.Model.Entity.CryptoMonnaie;
import ams_crypto.serveur.Model.Service.AlerteService;
import ams_crypto.serveur.Model.Service.CryptoInfoService;
import ams_crypto.serveur.Model.Service.CryptoMonnaieService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.data.domain.Pageable;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.AuthorityUtils;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.when;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.authentication;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(InfoCryptoController.class)
public class InfoCryptoControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private CryptoMonnaieService cryptoMonnaieService;

    @MockitoBean
    private CryptoInfoService cryptoInfoService;

    @MockitoBean
    private AlerteService alerteService;

    private CryptoMonnaie mockCrypto;

    @BeforeEach
    void setUp() {
        mockCrypto = new CryptoMonnaie("Bitcoin", "BTC");
        mockCrypto.setIdCrypto(1L);
    }

    private UsernamePasswordAuthenticationToken mockAuth() {
        return new UsernamePasswordAuthenticationToken(1L, null, AuthorityUtils.createAuthorityList("ROLE_USER"));
    }

    @Test
    @DisplayName("POST /addCrypto - Succès de l'ajout et déclenchement d'alertes")
    void testAddCrypto_Success() throws Exception {
        when(cryptoMonnaieService.getAllCryptoNames()).thenReturn(Arrays.asList("Ethereum"));
        when(cryptoMonnaieService.addCryptoMonnaie(anyString(), anyString())).thenReturn(mockCrypto);
        when(alerteService.checkAndTriggerAlertes(anyString(), anyFloat(), anyFloat(), anyFloat()))
                .thenReturn(new ArrayList<>());

        mockMvc.perform(post("/addCrypto")
                .with(authentication(mockAuth()))
                .with(csrf())
                .param("name", "Bitcoin")
                .param("symbol", "BTC")
                .param("priceUSD", "45000.0")
                .param("stock", "19000000")
                .param("volumeEchange", "1000000")
                .param("variation", "1.5")
                .param("stable", "1.0"))
                .andExpect(status().isOk())
                .andExpect(content().string("Crypto added successfully"));
    }

    @Test
    @DisplayName("GET /getInfoCrypto/{nom} - Récupérer l'historique paginé")
    void testGetInfoCrypto_Pagination() throws Exception {
        List<CryptoInfo> infoList = Arrays.asList(new CryptoInfo());
        when(cryptoMonnaieService.getCryptoInfoByCryptoMonnaieNameWithLimit(eq("Bitcoin"), any(Pageable.class)))
                .thenReturn(infoList);

        mockMvc.perform(get("/getInfoCrypto/Bitcoin")
                .with(authentication(mockAuth()))
                .param("limit", "5"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(1));
    }

    @Test
    @DisplayName("GET /getAllCryptoNamesAndSymbol - Récupérer la liste globale")
    void testGetAllCryptoName() throws Exception {
        List<List<String>> namesAndSymbols = Arrays.asList(Arrays.asList("Bitcoin", "BTC"));
        when(cryptoMonnaieService.getAllCryptoNamesAnsSymbols()).thenReturn(namesAndSymbols);

        mockMvc.perform(get("/getAllCryptoNamesAndSymbol")
                .with(authentication(mockAuth())))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0][0]").value("Bitcoin"));
    }

    @Test
    @DisplayName("GET /getInfoCryptoList - Récupérer les infos pour plusieurs cryptos")
    void testGetInfoCryptoList() throws Exception {
        List<List<CryptoInfo>> resultList = Arrays.asList(Arrays.asList(new CryptoInfo()));
        when(cryptoMonnaieService.getCryptoInfoByNameList(anyList(), any(Pageable.class)))
                .thenReturn(resultList);

        mockMvc.perform(get("/getInfoCryptoList")
                .with(authentication(mockAuth()))
                .param("names", "Bitcoin", "Ethereum")
                .param("limit", "10"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(1));
    }
}