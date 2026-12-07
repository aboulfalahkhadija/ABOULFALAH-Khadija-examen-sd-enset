package ma.enset.banking.virement.query.handlers;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import ma.enset.banking.virement.commonapi.events.VirementCreatedEvent;
import ma.enset.banking.virement.commonapi.events.VirementStatusUpdatedEvent;
import ma.enset.banking.virement.query.entities.Virement;
import ma.enset.banking.virement.query.repositories.VirementRepository;
import org.axonframework.eventhandling.EventHandler;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
@Slf4j
public class VirementEventHandler {

    private final VirementRepository virementRepository;

    @EventHandler
    public void on(VirementCreatedEvent event) {
        log.info("Projection VirementCreatedEvent: id={}, montant={}, statut={}",
                event.getId(), event.getMontant(), event.getStatut());
        Virement virement = Virement.builder()
                .id(event.getId())
                .beneficiaireId(event.getBeneficiaireId())
                .ribCompteDebite(event.getRibCompteDebite())
                .montant(event.getMontant())
                .description(event.getDescription())
                .date(event.getDate())
                .type(event.getType())
                .statut(event.getStatut())
                .build();
        virementRepository.save(virement);
    }

    @EventHandler
    public void on(VirementStatusUpdatedEvent event) {
        log.info("Projection VirementStatusUpdatedEvent: id={}, {} -> {}",
                event.getId(), event.getAncienStatut(), event.getNouveauStatut());
        virementRepository.findById(event.getId()).ifPresent(virement -> {
            virement.setStatut(event.getNouveauStatut());
            virementRepository.save(virement);
        });
    }
}
