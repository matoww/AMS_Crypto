package ams_crypto.serveur.Controller;

import ams_crypto.serveur.Model.DTO.Transactionrequest;
import ams_crypto.serveur.Model.Entity.CryptoInfo;
import ams_crypto.serveur.Model.Entity.CryptoMonnaie;
import ams_crypto.serveur.Model.Entity.Portefeuille;
import ams_crypto.serveur.Model.Entity.Transaction;
import ams_crypto.serveur.Model.Service.CryptoMonnaieService;
import ams_crypto.serveur.Model.Service.PortefeuilleService;
import ams_crypto.serveur.Model.Service.TransactionService;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.AuthorityUtils;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.util.Arrays;
import java.util.List;

import static org.mockito.Mockito.when;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.authentication;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(TransactionController.class)
public class TransactionControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private TransactionService transactionService;

    @MockitoBean
    private PortefeuilleService portefeuilleService;

    @MockitoBean
    private CryptoMonnaieService cryptoMonnaieService;

    @Autowired
    private ObjectMapper objectMapper;

    private final Long testUserId = 1L;
    private Portefeuille mockPortefeuille;
    private CryptoMonnaie mockCrypto;

    @BeforeEach
    void setUp() {
        mockPortefeuille = new Portefeuille();
        mockPortefeuille.setIdPortefeuille(10L);
        mockPortefeuille.setSolde(1000.0d);

        mockCrypto = new CryptoMonnaie("Bitcoin", "BTC");
        CryptoInfo info = new CryptoInfo();
        info.setPrixUSD(50000.0f);
        mockCrypto.setCryptoInfos(List.of(info));
    }

    private UsernamePasswordAuthenticationToken mockAuth() {
        return new UsernamePasswordAuthenticationToken(
            testUserId, 
            null, 
            AuthorityUtils.createAuthorityList("ROLE_USER")
        );
    }

    @Test
    @DisplayName("POST /newTransaction - Achat réussi (solde suffisant)")
    void testCreateTransaction_Achat_Success() throws Exception {
        Transactionrequest request = new Transactionrequest();
        request.setCryptoMonnaieName("Bitcoin");
        request.setNombre(1L);
        request.setTypeTransaction("ACHAT");

        mockCrypto.getCryptoInfos().get(0).setPrixUSD(500.0f);

        when(portefeuilleService.getPortefeuilleByIdUtilisateur(testUserId)).thenReturn(mockPortefeuille);
        when(cryptoMonnaieService.getCryptoMonnaieByName("Bitcoin")).thenReturn(mockCrypto);

        mockMvc.perform(post("/newTransaction")
                .with(authentication(mockAuth()))
                .with(csrf())
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isCreated())
                .andExpect(content().string("Transaction effectuée avec succès."));
    }

    @Test
    @DisplayName("POST /newTransaction - Échec de l'achat (solde insuffisant)")
    void testCreateTransaction_InsufficientBalance() throws Exception {
        Transactionrequest request = new Transactionrequest();
        request.setCryptoMonnaieName("Bitcoin");
        request.setNombre(1L);
        request.setTypeTransaction("ACHAT");

        when(portefeuilleService.getPortefeuilleByIdUtilisateur(testUserId)).thenReturn(mockPortefeuille);
        when(cryptoMonnaieService.getCryptoMonnaieByName("Bitcoin")).thenReturn(mockCrypto);

        mockMvc.perform(post("/newTransaction")
                .with(authentication(mockAuth()))
                .with(csrf())
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isBadRequest())
                .andExpect(content().string("Solde insuffisant pour cette transaction."));
    }

    @Test
    @DisplayName("POST /newTransaction - Cas de vente (pas de vérification de solde)")
    void testCreateTransaction_Vente() throws Exception {
        Transactionrequest request = new Transactionrequest();
        request.setCryptoMonnaieName("Bitcoin");
        request.setNombre(1L);
        request.setTypeTransaction("VENTE");

        when(portefeuilleService.getPortefeuilleByIdUtilisateur(testUserId)).thenReturn(mockPortefeuille);
        when(cryptoMonnaieService.getCryptoMonnaieByName("Bitcoin")).thenReturn(mockCrypto);

        mockMvc.perform(post("/newTransaction")
                .with(authentication(mockAuth()))
                .with(csrf())
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isCreated());
    }

    @Test
    @DisplayName("POST /getAllTransactions - Récupérer l'historique des transactions")
    void testGetAllTransactions() throws Exception {
        when(portefeuilleService.getPortefeuilleByIdUtilisateur(testUserId)).thenReturn(mockPortefeuille);
        when(transactionService.getAllTransactionsByPortefeuille(mockPortefeuille))
                .thenReturn(Arrays.asList(new Transaction()));

        mockMvc.perform(post("/getAllTransactions")
                .with(authentication(mockAuth()))
                .with(csrf()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(1));
    }
}