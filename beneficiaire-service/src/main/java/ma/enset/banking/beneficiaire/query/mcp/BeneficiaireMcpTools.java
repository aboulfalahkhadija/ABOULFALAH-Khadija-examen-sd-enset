package ma.enset.banking.beneficiaire.query.mcp;

import lombok.RequiredArgsConstructor;
import ma.enset.banking.beneficiaire.query.entities.Beneficiaire;
import ma.enset.banking.beneficiaire.query.repositories.BeneficiaireRepository;
import org.springframework.ai.tool.annotation.Tool;
import org.springframework.ai.tool.annotation.ToolParam;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class BeneficiaireMcpTools {

    private final BeneficiaireRepository beneficiaireRepository;

    @Tool(description = "Récupérer la liste complète de tous les bénéficiaires bancaires enregistrés (partie lecture)")
    public List<Beneficiaire> getAllBeneficiaires() {
        return beneficiaireRepository.findAll();
    }

    @Tool(description = "Rechercher des bénéficiaires par nom ou prénom")
    public List<Beneficiaire> searchBeneficiairesByName(
            @ToolParam(description = "Nom ou prénom partiel ou complet du bénéficiaire") String keyword) {
        return beneficiaireRepository.findByNomContainingIgnoreCaseOrPrenomContainingIgnoreCase(keyword, keyword);
    }

    @Tool(description = "Rechercher un bénéficiaire à partir de son numéro RIB à 24 chiffres")
    public Beneficiaire getBeneficiaireByRib(
            @ToolParam(description = "Numéro RIB à 24 chiffres") String rib) {
        return beneficiaireRepository.findByRib(rib).orElse(null);
    }
}
