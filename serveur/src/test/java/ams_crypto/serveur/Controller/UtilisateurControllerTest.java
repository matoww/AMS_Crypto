package ams_crypto.serveur.Controller;
import ams_crypto.serveur.Model.DTO.Actif; 
import ams_crypto.serveur.Model.Entity.Portefeuille;
import ams_crypto.serveur.Model.Service.ActifService;
import ams_crypto.serveur.Model.Service.PortefeuilleService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.AuthorityUtils;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.util.Arrays;

import static org.mockito.Mockito.when;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.authentication;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(UtilisateurController.class)
public class UtilisateurControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private PortefeuilleService portefeuilleService;

    @MockitoBean
    private ActifService actifService;

    private final Long testUserId = 1L;
    private Portefeuille mockPortefeuille;

    @BeforeEach
    void setUp() {
        mockPortefeuille = new Portefeuille();
        mockPortefeuille.setIdPortefeuille(10L);
        mockPortefeuille.setSolde(1500.0d);
    }

    private UsernamePasswordAuthenticationToken mockAuth() {
        return new UsernamePasswordAuthenticationToken(
            testUserId, 
            null, 
            AuthorityUtils.createAuthorityList("ROLE_USER")
        );
    }

    @Test
    @DisplayName("POST /getPortefeuille - Récupérer le solde de l'utilisateur")
    void testGetPortefeuille_Success() throws Exception {
        when(portefeuilleService.getPortefeuilleByIdUtilisateur(testUserId)).thenReturn(mockPortefeuille);

        mockMvc.perform(post("/getPortefeuille")
                .with(authentication(mockAuth()))
                .with(csrf()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.idPortefeuille").value(10L));
    }

    @Test
    @DisplayName("POST /getActif - Récupérer la liste des cryptos possédées")
    void testGetActif_Success() throws Exception {
        when(portefeuilleService.getPortefeuilleByIdUtilisateur(testUserId)).thenReturn(mockPortefeuille);
        when(actifService.getActifByPortefeuille(10L)).thenReturn(Arrays.asList(new Actif()));

        mockMvc.perform(post("/getActif")
                .with(authentication(mockAuth()))
                .with(csrf()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(1));
    }
}