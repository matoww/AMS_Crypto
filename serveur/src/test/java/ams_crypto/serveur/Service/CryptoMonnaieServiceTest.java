package ams_crypto.serveur.Service;

import ams_crypto.serveur.Model.Entity.CryptoInfo;
import ams_crypto.serveur.Model.Entity.CryptoMonnaie;
import ams_crypto.serveur.Model.Repository.CryptoMonnaieRepository;
import ams_crypto.serveur.Model.Service.CryptoMonnaieService;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;

import java.sql.Timestamp;
import java.util.Arrays;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class CryptoMonnaieServiceTest {

    @Mock
    private CryptoMonnaieRepository cryptoMonnaieRepository;

    @InjectMocks
    private CryptoMonnaieService cryptoMonnaieService;

    @Test
    @DisplayName("Noms - Récupérer tous les noms de cryptos")
    void testGetAllCryptoNames() {
        List<String> expectedNames = Arrays.asList("Bitcoin", "Ethereum");
        when(cryptoMonnaieRepository.findAllNames()).thenReturn(expectedNames);

        List<String> result = cryptoMonnaieService.getAllCryptoNames();

        assertEquals(2, result.size());
        assertTrue(result.contains("Bitcoin"));
        verify(cryptoMonnaieRepository).findAllNames();
    }

    @Test
    @DisplayName("Ajout - Vérifier la création d'une nouvelle crypto")
    void testAddCryptoMonnaie() {
        String name = "Cardano";
        String symbol = "ADA";
        CryptoMonnaie expected = new CryptoMonnaie(name, symbol);
        when(cryptoMonnaieRepository.save(any(CryptoMonnaie.class))).thenReturn(expected);

        CryptoMonnaie result = cryptoMonnaieService.addCryptoMonnaie(name, symbol);

        assertNotNull(result);
        assertEquals(name, result.getNom());
        verify(cryptoMonnaieRepository).save(any(CryptoMonnaie.class));
    }

    @Test
    @DisplayName("Pagination - Récupérer les infos avec une limite")
    void testGetCryptoInfoByCryptoMonnaieNameWithLimit() {
        Pageable limit = PageRequest.of(0, 10);
        List<CryptoInfo> mockInfos = Arrays.asList(new CryptoInfo(), new CryptoInfo());
        when(cryptoMonnaieRepository.findInfoByCryptoMonnaieNameWithLimit("Bitcoin", limit))
            .thenReturn(mockInfos);

        List<CryptoInfo> result = cryptoMonnaieService.getCryptoInfoByCryptoMonnaieNameWithLimit("Bitcoin", limit);

        assertEquals(2, result.size());
        verify(cryptoMonnaieRepository).findInfoByCryptoMonnaieNameWithLimit("Bitcoin", limit);
    }

    @Test
    @DisplayName("Date - Récupérer les infos à partir d'un timestamp")
    void testGetCryptoInfosWithDate() {
        Timestamp ts = new Timestamp(System.currentTimeMillis());
        when(cryptoMonnaieRepository.findInfoByCryptoMonnaieNameWithDate("Ethereum", ts))
            .thenReturn(Arrays.asList(new CryptoInfo()));

        List<CryptoInfo> result = cryptoMonnaieService.getCryptoInfosWithDate("Ethereum", ts);

        assertEquals(1, result.size());
        verify(cryptoMonnaieRepository).findInfoByCryptoMonnaieNameWithDate("Ethereum", ts);
    }

    @Test
    @DisplayName("Streams - Récupérer des listes d'infos pour plusieurs noms")
    void testGetCryptoInfoByNameList() {
        List<String> names = Arrays.asList("BTC", "ETH");
        Pageable limit = PageRequest.of(0, 5);
        
        when(cryptoMonnaieRepository.findInfoByCryptoMonnaieNameWithLimit(anyString(), eq(limit)))
            .thenReturn(Arrays.asList(new CryptoInfo()));

        List<List<CryptoInfo>> result = cryptoMonnaieService.getCryptoInfoByNameList(names, limit);

        assertEquals(2, result.size()); // Une liste par nom
        verify(cryptoMonnaieRepository, times(2)).findInfoByCryptoMonnaieNameWithLimit(anyString(), eq(limit));
    }

    @Test
    @DisplayName("Recherche - Trouver une crypto par son nom exact")
    void testGetCryptoMonnaieByName() {
        CryptoMonnaie btc = new CryptoMonnaie("Bitcoin", "BTC");
        when(cryptoMonnaieRepository.findByName("Bitcoin")).thenReturn(btc);

        CryptoMonnaie result = cryptoMonnaieService.getCryptoMonnaieByName("Bitcoin");

        assertNotNull(result);
        assertEquals("BTC", result.getSymbole());
    }
}