package ams_crypto.serveur.Model.Repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import ams_crypto.serveur.Model.Entity.Portefeuille;

@Repository
public interface PortefeuilleRepository extends JpaRepository<Portefeuille,Long> {
    @Query("Select p from Portefeuille p where p.utilisateur.id=:idUtilisateur")
    public Portefeuille getPortefeuilleByIdUtilisateur(Long idUtilisateur);
}
