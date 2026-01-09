package ams_crypto.serveur.Controller;

import ams_crypto.serveur.Model.DTO.Connexion;
import ams_crypto.serveur.Model.DTO.RefreshTokenRequest;
import ams_crypto.serveur.Model.DTO.Register;
import ams_crypto.serveur.Model.Entity.RefreshToken;
import ams_crypto.serveur.Model.Entity.Utilisateur;
import ams_crypto.serveur.Model.Service.RefreshTokenService;
import ams_crypto.serveur.Model.Service.UtilisateurService;
import ams_crypto.serveur.Model.Service.Auth.JwtService;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.util.Optional;

import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(AuthenticationController.class)
@AutoConfigureMockMvc(addFilters = false)
public class AuthenticationControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private JwtService jwtService;

    @MockitoBean
    private UtilisateurService utilisateurService;

    @MockitoBean
    private RefreshTokenService refreshTokenService;

    @Autowired
    private ObjectMapper objectMapper;

    private Utilisateur mockUser;

    @BeforeEach
    void setUp() {
        mockUser = new Utilisateur();
        mockUser.setId(1L);
        mockUser.setEmail("test@example.com");
        mockUser.setNomUtilisateur("testUser");
        mockUser.setRole("USER");
        mockUser.setMotDePasse("encodedPassword");
    }

    @Test
    @DisplayName("POST /auth/login - Connexion réussie")
    void testLogin_Success() throws Exception {
        Connexion connexion = new Connexion();
        connexion.setEmail("test@example.com");
        connexion.setMotDePasse("password123");

        RefreshToken mockRT = new RefreshToken();
        mockRT.setToken("refresh-token-uuid");

        when(utilisateurService.getUtilisateurByEmail("test@example.com")).thenReturn(mockUser);
        when(utilisateurService.checkPassword(mockUser, "password123")).thenReturn(true);
        when(jwtService.generateToken(mockUser)).thenReturn("jwt-token");
        when(refreshTokenService.findByUserId(1L)).thenReturn(Optional.of(mockRT));

        mockMvc.perform(post("/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(connexion)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.token").value("jwt-token"))
                .andExpect(jsonPath("$.refreshToken").value("refresh-token-uuid"));
    }

    @Test
    @DisplayName("POST /auth/login - Échec credentials")
    void testLogin_InvalidCredentials() throws Exception {
        Connexion connexion = new Connexion();
        connexion.setEmail("wrong@test.com");
        connexion.setMotDePasse("wrong");

        when(utilisateurService.getUtilisateurByEmail("wrong@test.com")).thenReturn(null);

        mockMvc.perform(post("/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(connexion)))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.error").value("Invalid credentials"));
    }

    @Test
    @DisplayName("POST /auth/register - Inscription réussie")
    void testRegister_Success() throws Exception {
        Register register = new Register();
        register.setNomUtilisateur("newUser");
        register.setEmail("new@test.com");
        register.setMotDePasse("pass123");

        mockMvc.perform(post("/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(register)))
                .andExpect(status().isOk())
                .andExpect(content().string("User registered successfully"));
    }

    @Test
    @DisplayName("POST /auth/refresh - Rafraîchir token")
    void testRefreshToken_Success() throws Exception {
        RefreshTokenRequest request = new RefreshTokenRequest();
        request.setRefreshToken("token-xyz");

        RefreshToken tokenEntity = new RefreshToken();
        tokenEntity.setUtilisateur(mockUser);
        tokenEntity.setToken("token-xyz");

        when(refreshTokenService.findByToken("token-xyz")).thenReturn(Optional.of(tokenEntity));
        when(refreshTokenService.verifyExpiration(tokenEntity)).thenReturn(tokenEntity);
        when(jwtService.generateToken(mockUser)).thenReturn("new-jwt");

        mockMvc.perform(post("/auth/refresh")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.accessToken").value("new-jwt"));
    }
}