package ams_crypto.serveur.Controller;

import ams_crypto.serveur.Model.Entity.Favori;
import ams_crypto.serveur.Model.Service.FavoriService;
import com.fasterxml.jackson.databind.ObjectMapper;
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

@WebMvcTest(FavoriController.class)
public class FavoriControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private FavoriService favoriService;

    @Autowired
    private ObjectMapper objectMapper;

    private final Long testUserId = 1L;

    private UsernamePasswordAuthenticationToken mockAuth() {
        return new UsernamePasswordAuthenticationToken(
            testUserId, 
            null, 
            AuthorityUtils.createAuthorityList("ROLE_USER")
        );
    }

    @Test
    @DisplayName("GET /favoris - Récupérer la liste des favoris")
    void testGetFavoris() throws Exception {
        when(favoriService.getFavorisByUserId(testUserId)).thenReturn(Arrays.asList(new Favori()));

        mockMvc.perform(get("/favoris")
                .with(authentication(mockAuth())))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(1));
    }

    @Test
    @DisplayName("POST /favoris/add - Ajouter une crypto en favori")
    void testAddFavori() throws Exception {
        Map<String, String> body = new HashMap<>();
        body.put("cryptoName", "Bitcoin");
        
        when(favoriService.addFavori(eq(testUserId), eq("Bitcoin"))).thenReturn(new Favori());

        mockMvc.perform(post("/favoris/add")
                        .with(authentication(mockAuth()))
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(body)))
                .andExpect(status().isOk());
    }

    @Test
    @DisplayName("POST /favoris/remove - Supprimer un favori")
    void testRemoveFavori() throws Exception {
        Map<String, String> body = new HashMap<>();
        body.put("cryptoName", "Ethereum");

        mockMvc.perform(post("/favoris/remove")
                        .with(authentication(mockAuth()))
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(body)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true));
    }

    @Test
    @DisplayName("POST /favoris/toggle - Inverser l'état d'un favori")
    void testToggleFavori() throws Exception {
        Map<String, String> body = new HashMap<>();
        body.put("cryptoName", "Bitcoin");
        
        when(favoriService.toggleFavori(eq(testUserId), eq("Bitcoin"))).thenReturn(true);

        mockMvc.perform(post("/favoris/toggle")
                        .with(authentication(mockAuth()))
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(body)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.isFavori").value(true));
    }

    @Test
    @DisplayName("GET /favoris/check/{cryptoName} - Vérifier si en favori")
    void testCheckFavori() throws Exception {
        when(favoriService.isFavori(testUserId, "Bitcoin")).thenReturn(true);

        mockMvc.perform(get("/favoris/check/Bitcoin")
                .with(authentication(mockAuth())))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.isFavori").value(true));
    }

    @Test
    @DisplayName("Error Handling - Retourner BadRequest si le service échoue")
    void testGetFavoris_Error() throws Exception {
        when(favoriService.getFavorisByUserId(testUserId)).thenThrow(new RuntimeException("Erreur favoris"));

        mockMvc.perform(get("/favoris")
                .with(authentication(mockAuth())))
                .andExpect(status().isBadRequest())
                .andExpect(content().string("Erreur favoris"));
    }
}