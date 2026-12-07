package ma.enset.banking.virement.query.repositories;

import ma.enset.banking.virement.commonapi.enums.StatutVirement;
import ma.enset.banking.virement.query.entities.Virement;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface VirementRepository extends JpaRepository<Virement, String> {

    List<Virement> findByBeneficiaireId(String beneficiaireId);

    List<Virement> findByStatut(StatutVirement statut);

    List<Virement> findByRibCompteDebite(String ribCompteDebite);
}
