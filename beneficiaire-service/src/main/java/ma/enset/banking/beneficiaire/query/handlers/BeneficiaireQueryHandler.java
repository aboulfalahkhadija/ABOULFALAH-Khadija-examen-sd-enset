package ma.enset.banking.beneficiaire.query.handlers;

import lombok.RequiredArgsConstructor;
import ma.enset.banking.beneficiaire.commonapi.dtos.BeneficiaireListResponse;
import ma.enset.banking.beneficiaire.commonapi.queries.GetAllBeneficiairesQuery;
import ma.enset.banking.beneficiaire.commonapi.queries.GetBeneficiaireByIdQuery;
import ma.enset.banking.beneficiaire.commonapi.queries.GetBeneficiaireByRibQuery;
import ma.enset.banking.beneficiaire.query.entities.Beneficiaire;
import ma.enset.banking.beneficiaire.query.repositories.BeneficiaireRepository;
import org.axonframework.queryhandling.QueryHandler;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class BeneficiaireQueryHandler {

    private final BeneficiaireRepository beneficiaireRepository;

    @QueryHandler
    public BeneficiaireListResponse handle(GetAllBeneficiairesQuery query) {
        return new BeneficiaireListResponse(beneficiaireRepository.findAll());
    }

    @QueryHandler
    public Beneficiaire handle(GetBeneficiaireByIdQuery query) {
        return beneficiaireRepository.findById(query.getId())
                .orElseThrow(() -> new RuntimeException("Bénéficiaire introuvable avec l'identifiant : " + query.getId()));
    }

    @QueryHandler
    public Beneficiaire handle(GetBeneficiaireByRibQuery query) {
        return beneficiaireRepository.findByRib(query.getRib())
                .orElseThrow(() -> new RuntimeException("Bénéficiaire introuvable avec le RIB : " + query.getRib()));
    }
}
