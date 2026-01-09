package ams_crypto.serveur.Service;

import ams_crypto.serveur.Model.Entity.Utilisateur;
import ams_crypto.serveur.Model.Repository.UtilisateurRepository;
import ams_crypto.serveur.Model.Service.UtilisateurService;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class UtilisateurServiceTest {

    @Mock
    private UtilisateurRepository utilisateurRepository;

    @Mock
    private BCryptPasswordEncoder passwordEncoder;

    @InjectMocks
    private UtilisateurService utilisateurService;

    private Utilisateur testUser;

    @BeforeEach
    void setUp() {
        testUser = new Utilisateur();
        testUser.setId(1L);
        testUser.setNomUtilisateur("JohnDoe");
        testUser.setEmail("john@example.com");
        testUser.setMotDePasse("rawPassword123");
    }

    @Test
    @DisplayName("Sauvegarde - Initialisation complète d'un nouvel utilisateur")
    void testSaveUtilisateur_ComplexLogic() {
        when(passwordEncoder.encode("rawPassword123")).thenReturn("encodedHash123");
        when(utilisateurRepository.save(any(Utilisateur.class))).thenAnswer(invocation -> invocation.getArgument(0));

        Utilisateur savedUser = utilisateurService.saveUtilisateur(testUser);

        assertNotNull(savedUser.getPortefeuille(), "Un portefeuille doit être créé automatiquement");
        assertEquals(0.0, savedUser.getPortefeuille().getSolde(), "Le solde initial doit être de 0.0");
        assertEquals("USER", savedUser.getRole(), "Le rôle par défaut doit être USER");
        assertEquals("encodedHash123", savedUser.getMotDePasse(), "Le mot de passe doit être haché");
        
        verify(passwordEncoder).encode("rawPassword123");
        verify(utilisateurRepository).save(testUser);
    }

    @Test
    @DisplayName("Récupération - Trouver par ID")
    void testGetUtilisateurById() {
        when(utilisateurRepository.findById(1L)).thenReturn(Optional.of(testUser));

        Utilisateur result = utilisateurService.getUtilisateurById(1L);

        assertNotNull(result);
        assertEquals("JohnDoe", result.getNomUtilisateur());
    }

    @Test
    @DisplayName("Recherche - Trouver par Email")
    void testGetUtilisateurByEmail() {
        when(utilisateurRepository.findByEmail("john@example.com")).thenReturn(testUser);

        Utilisateur result = utilisateurService.getUtilisateurByEmail("john@example.com");

        assertNotNull(result);
        assertEquals(1L, result.getId());
    }

    @Test
    @DisplayName("Sécurité - Vérification correcte du mot de passe")
    void testCheckPassword() {
        testUser.setMotDePasse("encodedHash");
        when(passwordEncoder.matches("rawPassword123", "encodedHash")).thenReturn(true);

        boolean isValid = utilisateurService.checkPassword(testUser, "rawPassword123");

        assertTrue(isValid);
        verify(passwordEncoder).matches("rawPassword123", "encodedHash");
    }
}