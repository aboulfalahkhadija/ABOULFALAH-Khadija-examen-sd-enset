package ma.enset.banking.virement.query.handlers;

import lombok.RequiredArgsConstructor;
import ma.enset.banking.virement.commonapi.queries.GetAllVirementsQuery;
import ma.enset.banking.virement.commonapi.queries.GetVirementByIdQuery;
import ma.enset.banking.virement.commonapi.queries.GetVirementsByBeneficiaireIdQuery;
import ma.enset.banking.virement.commonapi.queries.GetVirementsByStatutQuery;
import ma.enset.banking.virement.query.entities.Virement;
import ma.enset.banking.virement.query.repositories.VirementRepository;
import org.axonframework.queryhandling.QueryHandler;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class VirementQueryHandler {

    private final VirementRepository virementRepository;

    @QueryHandler
    public List<Virement> handle(GetAllVirementsQuery query) {
        return virementRepository.findAll();
    }

    @QueryHandler
    public Virement handle(GetVirementByIdQuery query) {
        return virementRepository.findById(query.getId())
                .orElseThrow(() -> new RuntimeException("Virement introuvable avec l'identifiant : " + query.getId()));
    }

    @QueryHandler
    public List<Virement> handle(GetVirementsByBeneficiaireIdQuery query) {
        return virementRepository.findByBeneficiaireId(query.getBeneficiaireId());
    }

    @QueryHandler
    public List<Virement> handle(GetVirementsByStatutQuery query) {
        return virementRepository.findByStatut(query.getStatut());
    }
}
