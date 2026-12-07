package ma.enset.banking.virement.query.handlers;

import lombok.RequiredArgsConstructor;
import ma.enset.banking.virement.commonapi.dtos.VirementListResponse;
import ma.enset.banking.virement.commonapi.queries.GetAllVirementsQuery;
import ma.enset.banking.virement.commonapi.queries.GetVirementByIdQuery;
import ma.enset.banking.virement.commonapi.queries.GetVirementsByBeneficiaireIdQuery;
import ma.enset.banking.virement.commonapi.queries.GetVirementsByStatutQuery;
import ma.enset.banking.virement.query.entities.Virement;
import ma.enset.banking.virement.query.repositories.VirementRepository;
import org.axonframework.queryhandling.QueryHandler;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class VirementQueryHandler {

    private final VirementRepository virementRepository;

    @QueryHandler
    public VirementListResponse handle(GetAllVirementsQuery query) {
        return new VirementListResponse(virementRepository.findAll());
    }

    @QueryHandler
    public Virement handle(GetVirementByIdQuery query) {
        return virementRepository.findById(query.getId())
                .orElseThrow(() -> new RuntimeException("Virement introuvable avec l'identifiant : " + query.getId()));
    }

    @QueryHandler
    public VirementListResponse handle(GetVirementsByBeneficiaireIdQuery query) {
        return new VirementListResponse(virementRepository.findByBeneficiaireId(query.getBeneficiaireId()));
    }

    @QueryHandler
    public VirementListResponse handle(GetVirementsByStatutQuery query) {
        return new VirementListResponse(virementRepository.findByStatut(query.getStatut()));
    }
}
