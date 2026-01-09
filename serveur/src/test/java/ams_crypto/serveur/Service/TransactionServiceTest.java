package ams_crypto.serveur.Service;

import ams_crypto.serveur.Model.Entity.Actif;
import ams_crypto.serveur.Model.Entity.CryptoMonnaie;
import ams_crypto.serveur.Model.Entity.Portefeuille;
import ams_crypto.serveur.Model.Entity.Transaction;
import ams_crypto.serveur.Model.Repository.ActifRepository;
import ams_crypto.serveur.Model.Repository.PortefeuilleRepository;
import ams_crypto.serveur.Model.Repository.TransactionRepository;
import ams_crypto.serveur.Model.Service.TransactionService;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Arrays;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class TransactionServiceTest {

    @Mock private PortefeuilleRepository portefeuillerRepository;
    @Mock private TransactionRepository transactionRepository;
    @Mock private ActifRepository actifRepository;

    @InjectMocks
    private TransactionService transactionService;

    private Portefeuille mockPortefeuille;
    private CryptoMonnaie mockCrypto;
    private Long idPortefeuille = 1L;
    private Long idCrypto = 10L;

    @BeforeEach
    void setUp() {
        mockPortefeuille = new Portefeuille();
        mockPortefeuille.setIdPortefeuille(idPortefeuille);
        mockPortefeuille.setSolde(1000.0d);

        mockCrypto = new CryptoMonnaie("Bitcoin", "BTC");
        mockCrypto.setIdCrypto(idCrypto);
    }

    @Test
    @DisplayName("Achat - Créer un nouvel actif si l'utilisateur n'en possède pas")
    void testCreateTransaction_Achat_NewActif() {
        // Arrange
        float montantTotal = 200.0f;
        Long quantite = 2L;
        // L'utilisateur ne possède pas encore de BTC
        when(actifRepository.getActifByPortefeuilleAndCrypto(idPortefeuille, idCrypto)).thenReturn(null);

        // Act
        transactionService.createTransaction(mockPortefeuille, mockCrypto, quantite, "ACHAT", montantTotal);

        // Assert
        assertEquals(800.0d, mockPortefeuille.getSolde()); // 1000 - 200
        verify(actifRepository).save(argThat(actif -> 
            actif.getPossede().equals(quantite) && 
            actif.getCrypto().equals(mockCrypto)
        ));
        verify(transactionRepository).save(any(Transaction.class));
        verify(portefeuillerRepository).save(mockPortefeuille);
    }

    @Test
    @DisplayName("Achat - Mettre à jour la quantité si l'actif existe déjà")
    void testCreateTransaction_Achat_ExistingActif() {
        // Arrange
        Actif existingActif = new Actif();
        existingActif.setPossede(5L);
        when(actifRepository.getActifByPortefeuilleAndCrypto(idPortefeuille, idCrypto)).thenReturn(existingActif);

        // Act
        transactionService.createTransaction(mockPortefeuille, mockCrypto, 3L, "ACHAT", 300.0f);

        // Assert
        assertEquals(700.0d, mockPortefeuille.getSolde());
        assertEquals(8L, existingActif.getPossede()); // 5 + 3
        verify(actifRepository).save(existingActif);
    }

    @Test
    @DisplayName("Vente - Augmenter le solde et réduire la quantité d'actifs")
    void testCreateTransaction_Vente_Success() {
        // Arrange
        Actif existingActif = new Actif();
        existingActif.setPossede(10L);
        when(actifRepository.getActifByPortefeuilleAndCrypto(idPortefeuille, idCrypto)).thenReturn(existingActif);

        // Act
        transactionService.createTransaction(mockPortefeuille, mockCrypto, 4L, "VENTE", 400.0f);

        // Assert
        assertEquals(1400.0d, mockPortefeuille.getSolde()); // 1000 + 400
        assertEquals(6L, existingActif.getPossede()); // 10 - 4
        verify(actifRepository).save(existingActif);
    }

    @Test
    @DisplayName("Vente - Échec si la quantité possédée est insuffisante")
    void testCreateTransaction_Vente_InsufficientFunds() {
        // Arrange
        Actif existingActif = new Actif();
        existingActif.setPossede(2L);
        when(actifRepository.getActifByPortefeuilleAndCrypto(idPortefeuille, idCrypto)).thenReturn(existingActif);

        // Act & Assert
        // Le code actuel lève une IllegalArgumentException si les conditions de vente ne sont pas remplies
        assertThrows(IllegalArgumentException.class, () -> {
            transactionService.createTransaction(mockPortefeuille, mockCrypto, 5L, "VENTE", 500.0f);
        });
        verify(portefeuillerRepository, never()).save(any());
    }

    @Test
    @DisplayName("Erreur - Lever une exception pour un type de transaction inconnu")
    void testCreateTransaction_InvalidType() {
        // Act & Assert
        assertThrows(IllegalArgumentException.class, () -> {
            transactionService.createTransaction(mockPortefeuille, mockCrypto, 1L, "HOLD", 100.0f);
        });
    }

    @Test
    @DisplayName("Historique - Récupérer toutes les transactions d'un portefeuille")
    void testGetAllTransactionsByPortefeuille() {
        // Arrange
        when(transactionRepository.findAllByPortefeuilleId(idPortefeuille))
            .thenReturn(Arrays.asList(new Transaction(), new Transaction()));

        // Act
        List<Transaction> result = transactionService.getAllTransactionsByPortefeuille(mockPortefeuille);

        // Assert
        assertEquals(2, result.size());
        verify(transactionRepository).findAllByPortefeuilleId(idPortefeuille);
    }
}