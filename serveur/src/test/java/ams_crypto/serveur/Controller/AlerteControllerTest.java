package ams_crypto.serveur.Controller;

import ams_crypto.serveur.Model.Entity.Alerte;
import ams_crypto.serveur.Model.Service.AlerteService;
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
import java.util.HashMap;
import java.util.Map;

import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.when;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.authentication;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(AlerteController.class)
public class AlerteControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private AlerteService alerteService;

    @Autowired
    private ObjectMapper objectMapper;

    private Alerte sampleAlerte;
    private final Long testUserId = 1L;

    @BeforeEach
    void setUp() {
        sampleAlerte = new Alerte();
        sampleAlerte.setIdAlerte(100L);
        sampleAlerte.setSeuilValeur(50000.0);
    }

    private UsernamePasswordAuthenticationToken mockAuth() {
        return new UsernamePasswordAuthenticationToken(
            testUserId, 
            null, 
            AuthorityUtils.createAuthorityList("ROLE_USER")
        );
    }

    @Test
    @DisplayName("GET /alertes - Récupérer la liste des alertes")
    void testGetAlertes() throws Exception {
        when(alerteService.getAlertesByUserId(testUserId)).thenReturn(Arrays.asList(sampleAlerte));

        mockMvc.perform(get("/alertes")
                .with(authentication(mockAuth())))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].idAlerte").value(100L));
    }

    @Test
    @DisplayName("POST /alertes/create - Créer une alerte avec corps JSON")
    void testCreateAlerte() throws Exception {
        Map<String, Object> body = new HashMap<>();
        body.put("cryptoName", "Bitcoin");
        body.put("typeCondition", "SUPERIEUR");
        body.put("typeMetrique", "PRIX");
        body.put("seuilValeur", 60000.0);

        when(alerteService.createAlerte(eq(testUserId), anyString(), anyString(), anyString(), anyDouble(), any(), anyString()))
                .thenReturn(sampleAlerte);

        mockMvc.perform(post("/alertes/create")
                        .with(authentication(mockAuth()))
                        .with(csrf()) 
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(body)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.idAlerte").value(100L));
    }

    @Test
    @DisplayName("DELETE /alertes/{id} - Supprimer une alerte")
    void testDeleteAlerte() throws Exception {
        mockMvc.perform(delete("/alertes/100")
                        .with(authentication(mockAuth()))
                        .with(csrf()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true));
    }

    @Test
    @DisplayName("POST /alertes/toggle/{id} - Activer/Désactiver une alerte")
    void testToggleAlerte_Success() throws Exception {
        when(alerteService.toggleAlerte(eq(testUserId), eq(100L))).thenReturn(sampleAlerte);

        mockMvc.perform(post("/alertes/toggle/100")
                        .with(authentication(mockAuth()))
                        .with(csrf()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.idAlerte").value(100L));
    }

    @Test
    @DisplayName("GET /alertes/count - Compter les alertes actives")
    void testCountActiveAlertes() throws Exception {
        when(alerteService.countActiveAlertes(testUserId)).thenReturn(5L);

        mockMvc.perform(get("/alertes/count")
                .with(authentication(mockAuth())))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.count").value(5));
    }

    @Test
    @DisplayName("Error Handling - Retourner BadRequest en cas d'erreur de service")
    void testGetAlertes_Error() throws Exception {
        when(alerteService.getAlertesByUserId(testUserId)).thenThrow(new RuntimeException("Erreur simulée"));

        mockMvc.perform(get("/alertes")
                .with(authentication(mockAuth())))
                .andExpect(status().isBadRequest())
                .andExpect(content().string("Erreur simulée"));
    }
}