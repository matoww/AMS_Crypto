package ams_crypto.serveur.Service;

import ams_crypto.serveur.Model.Entity.CryptoInfo;
import ams_crypto.serveur.Model.Entity.CryptoMonnaie;
import ams_crypto.serveur.Model.Repository.CryptoInfoRepository;
import ams_crypto.serveur.Model.Service.CryptoInfoService;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.sql.Timestamp;
import java.time.Instant;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class CryptoInfoServiceTest {

    @Mock
    private CryptoInfoRepository cryptoInfoRepository;

    @InjectMocks
    private CryptoInfoService cryptoInfoService;

    private CryptoInfo sampleInfo;

    @BeforeEach
    void setUp() {
        CryptoMonnaie btc = new CryptoMonnaie("Bitcoin", "BTC");
        sampleInfo = new CryptoInfo(
            null, 
            45000.0f, 
            19000000.0f, 
            1000000000.0f, 
            1.5f, 
            0.0f, 
            btc, 
            Timestamp.from(Instant.now())
        );
    }

    @Test
    @DisplayName("Sauvegarde - Vérifier que l'entité est bien transmise au repository")
    void testAddCryptoInfo_Success() {
        when(cryptoInfoRepository.save(any(CryptoInfo.class))).thenReturn(sampleInfo);

        CryptoInfo savedInfo = cryptoInfoService.addCryptoInfo(sampleInfo);

        assertNotNull(savedInfo);
        assertEquals(45000.0f, savedInfo.getPrixUSD());
        
        verify(cryptoInfoRepository, times(1)).save(sampleInfo);
    }

    @Test
    @DisplayName("Sauvegarde - Gestion d'une erreur repository")
    void testAddCryptoInfo_RepositoryError() {
        when(cryptoInfoRepository.save(any(CryptoInfo.class)))
            .thenThrow(new RuntimeException("Erreur de base de données"));

        assertThrows(RuntimeException.class, () -> {
            cryptoInfoService.addCryptoInfo(sampleInfo);
        });
    }
}