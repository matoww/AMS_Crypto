package ams_crypto.serveur.Controller;

import ams_crypto.serveur.Model.Service.PasswordResetTokenService;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.util.HashMap;
import java.util.Map;

import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(PasswordResetController.class)
@AutoConfigureMockMvc(addFilters = false)
public class PasswordResetControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private PasswordResetTokenService passwordResetService;

    @Autowired
    private ObjectMapper objectMapper;

    @Test
    @DisplayName("POST /auth/forgot-password - Doit toujours retourner 200 pour la sécurité")
    void testForgotPassword_Success() throws Exception {
        Map<String, String> body = new HashMap<>();
        body.put("email", "test@example.com");

        mockMvc.perform(post("/auth/forgot-password")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(body)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.message").value(org.hamcrest.Matchers.containsString("Si un compte existe")));
    }

    @Test
    @DisplayName("POST /auth/forgot-password - Erreur si l'email est manquant")
    void testForgotPassword_NoEmail() throws Exception {
        Map<String, String> body = new HashMap<>();

        mockMvc.perform(post("/auth/forgot-password")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(body)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.success").value(false))
                .andExpect(jsonPath("$.message").value("Email requis"));
    }

    @Test
    @DisplayName("GET /auth/validate-reset-token - Vérifier la validité du token")
    void testValidateResetToken() throws Exception {
        when(passwordResetService.validateToken("token-valide")).thenReturn(true);
        when(passwordResetService.validateToken("token-invalide")).thenReturn(false);

        mockMvc.perform(get("/auth/validate-reset-token")
                        .param("token", "token-valide"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.valid").value(true));

        mockMvc.perform(get("/auth/validate-reset-token")
                        .param("token", "token-invalide"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.valid").value(false));
    }

    @Test
    @DisplayName("POST /auth/reset-password - Succès de la réinitialisation")
    void testResetPassword_Success() throws Exception {
        Map<String, String> body = new HashMap<>();
        body.put("token", "token-xyz");
        body.put("newPassword", "securePass123");

        when(passwordResetService.resetPassword("token-xyz", "securePass123")).thenReturn(true);

        mockMvc.perform(post("/auth/reset-password")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(body)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.message").value("Mot de passe réinitialisé avec succès"));
    }

    @Test
    @DisplayName("POST /auth/reset-password - Erreur si le mot de passe est trop court")
    void testResetPassword_TooShort() throws Exception {
        Map<String, String> body = new HashMap<>();
        body.put("token", "token-xyz");
        body.put("newPassword", "123");

        mockMvc.perform(post("/auth/reset-password")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(body)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value("Le mot de passe doit contenir au moins 6 caractères"));
    }
}