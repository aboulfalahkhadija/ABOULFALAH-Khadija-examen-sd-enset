package ma.enset.banking.beneficiaire.query.handlers;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import ma.enset.banking.beneficiaire.commonapi.events.BeneficiaireCreatedEvent;
import ma.enset.banking.beneficiaire.commonapi.events.BeneficiaireUpdatedEvent;
import ma.enset.banking.beneficiaire.query.entities.Beneficiaire;
import ma.enset.banking.beneficiaire.query.repositories.BeneficiaireRepository;
import org.axonframework.eventhandling.EventHandler;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
@Slf4j
public class BeneficiaireEventHandler {

    private final BeneficiaireRepository beneficiaireRepository;

    @EventHandler
    public void on(BeneficiaireCreatedEvent event) {
        log.info("Projection BeneficiaireCreatedEvent: id={}, nom={}, prenom={}",
                event.getId(), event.getNom(), event.getPrenom());
        Beneficiaire beneficiaire = Beneficiaire.builder()
                .id(event.getId())
                .nom(event.getNom())
                .prenom(event.getPrenom())
                .rib(event.getRib())
                .type(event.getType())
                .build();
        beneficiaireRepository.save(beneficiaire);
    }

    @EventHandler
    public void on(BeneficiaireUpdatedEvent event) {
        log.info("Projection BeneficiaireUpdatedEvent: id={}", event.getId());
        beneficiaireRepository.findById(event.getId()).ifPresent(beneficiaire -> {
            beneficiaire.setNom(event.getNom());
            beneficiaire.setPrenom(event.getPrenom());
            beneficiaire.setRib(event.getRib());
            beneficiaire.setType(event.getType());
            beneficiaireRepository.save(beneficiaire);
        });
    }
}
