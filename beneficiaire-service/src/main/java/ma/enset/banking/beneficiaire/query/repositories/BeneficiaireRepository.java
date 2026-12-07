package ma.enset.banking.beneficiaire.query.repositories;

import ma.enset.banking.beneficiaire.query.entities.Beneficiaire;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface BeneficiaireRepository extends JpaRepository<Beneficiaire, String> {

    Optional<Beneficiaire> findByRib(String rib);

    List<Beneficiaire> findByNomContainingIgnoreCaseOrPrenomContainingIgnoreCase(String nom, String prenom);
}
