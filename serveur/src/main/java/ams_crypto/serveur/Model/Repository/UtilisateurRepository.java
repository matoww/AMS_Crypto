package ams_crypto.serveur.Model.Repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import ams_crypto.serveur.Model.Entity.Utilisateur;

@Repository
public interface UtilisateurRepository extends JpaRepository<Utilisateur, Long> {
    @Query("SELECT u FROM Utilisateur u WHERE u.nomUtilisateur = ?1")
    public Utilisateur findByNomUtilisateur(String nomUtilisateur);

    @Query("SELECT u FROM Utilisateur u WHERE u.email = ?1")
    public Utilisateur findByEmail(String email);
     
}
