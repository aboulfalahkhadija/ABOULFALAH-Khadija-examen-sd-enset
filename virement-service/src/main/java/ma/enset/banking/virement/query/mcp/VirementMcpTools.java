package ma.enset.banking.virement.query.mcp;

import lombok.RequiredArgsConstructor;
import ma.enset.banking.virement.commonapi.enums.StatutVirement;
import ma.enset.banking.virement.query.entities.Virement;
import ma.enset.banking.virement.query.repositories.VirementRepository;
import org.springframework.ai.tool.annotation.Tool;
import org.springframework.ai.tool.annotation.ToolParam;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class VirementMcpTools {

    private final VirementRepository virementRepository;

    @Tool(description = "Récupérer la liste complète de tous les virements bancaires (partie lecture)")
    public List<Virement> getAllVirements() {
        return virementRepository.findAll();
    }

    @Tool(description = "Récupérer les virements filtrés par statut : PENDING, EXECUTED, REJECTED ou CANCELED")
    public List<Virement> getVirementsByStatut(
            @ToolParam(description = "Statut du virement : PENDING, EXECUTED, REJECTED ou CANCELED") String statut) {
        StatutVirement statutEnum = StatutVirement.valueOf(statut.trim().toUpperCase());
        return virementRepository.findByStatut(statutEnum);
    }

    @Tool(description = "Récupérer tous les virements destinés à un bénéficiaire donné via son identifiant")
    public List<Virement> getVirementsByBeneficiaireId(
            @ToolParam(description = "Identifiant unique du bénéficiaire") String beneficiaireId) {
        return virementRepository.findByBeneficiaireId(beneficiaireId);
    }

    @Tool(description = "Obtenir un résumé statistique des virements (total, montant cumulé en DH et répartition par statut)")
    public Map<String, Object> getVirementsSummary() {
        List<Virement> virements = virementRepository.findAll();
        double totalMontant = virements.stream().mapToDouble(Virement::getMontant).sum();
        Map<String, Long> parStatut = virements.stream()
                .collect(Collectors.groupingBy(v -> v.getStatut().name(), Collectors.counting()));
        return Map.of(
                "nombreTotal", virements.size(),
                "montantCumuleDH", totalMontant,
                "repartitionParStatut", parStatut
        );
    }
}
