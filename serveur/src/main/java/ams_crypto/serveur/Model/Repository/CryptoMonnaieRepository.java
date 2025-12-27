package ams_crypto.serveur.Model.Repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import ams_crypto.serveur.Model.Entity.CryptoMonnaie;

@Repository
public interface CryptoMonnaieRepository extends JpaRepository<CryptoMonnaie,Long>{
    @Query("SELECT c.nom from CryptoMonnaie c")
    public List<String> findAllNames();

    @Query("SELECT c from CryptoMonnaie c WHERE c.nom = :name")
    public CryptoMonnaie findByName(String name);
}
