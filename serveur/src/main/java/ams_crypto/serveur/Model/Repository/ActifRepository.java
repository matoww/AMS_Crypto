package ams_crypto.serveur.Model.Repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import ams_crypto.serveur.Model.DTO.ActifByPortefeuille;
import ams_crypto.serveur.Model.Entity.Actif;
import ams_crypto.serveur.Model.Entity.Specific_key.ActifKey;

@Repository
public interface ActifRepository extends JpaRepository<Actif,ActifKey> {

    @Query("Select a.crypto, a.possede from Actif a where a.portefeuille.idPortefeuille=:portefeuille ")
    public List<ActifByPortefeuille> getActifByPortefeuille(Long portefeuille);

    @Query("Select a from Actif a where a.portefeuille.idPortefeuille=:portefeuille and a.crypto.idCrypto=:idCryptoMonnaie")
    public Actif getActifByPortefeuilleAndCrypto(Long portefeuille, Long idCryptoMonnaie);
}
