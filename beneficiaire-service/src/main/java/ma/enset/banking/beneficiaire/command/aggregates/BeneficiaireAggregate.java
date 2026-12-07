package ma.enset.banking.beneficiaire.command.aggregates;

import lombok.NoArgsConstructor;
import ma.enset.banking.beneficiaire.commonapi.commands.CreateBeneficiaireCommand;
import ma.enset.banking.beneficiaire.commonapi.commands.UpdateBeneficiaireCommand;
import ma.enset.banking.beneficiaire.commonapi.enums.TypeBeneficiaire;
import ma.enset.banking.beneficiaire.commonapi.events.BeneficiaireCreatedEvent;
import ma.enset.banking.beneficiaire.commonapi.events.BeneficiaireUpdatedEvent;
import ma.enset.banking.beneficiaire.commonapi.exceptions.InvalidBeneficiaireException;
import org.axonframework.commandhandling.CommandHandler;
import org.axonframework.eventsourcing.EventSourcingHandler;
import org.axonframework.modelling.command.AggregateIdentifier;
import org.axonframework.modelling.command.AggregateLifecycle;
import org.axonframework.spring.stereotype.Aggregate;

import java.util.regex.Pattern;

@Aggregate
@NoArgsConstructor
public class BeneficiaireAggregate {

    private static final Pattern RIB_PATTERN = Pattern.compile("^[0-9]{24}$");

    @AggregateIdentifier
    private String id;
    private String nom;
    private String prenom;
    private String rib;
    private TypeBeneficiaire type;

    @CommandHandler
    public BeneficiaireAggregate(CreateBeneficiaireCommand command) {
        validateBeneficiaire(command.getNom(), command.getPrenom(), command.getRib(), command.getType());

        AggregateLifecycle.apply(new BeneficiaireCreatedEvent(
                command.getId(),
                command.getNom().trim(),
                command.getPrenom().trim(),
                normalizeRib(command.getRib()),
                command.getType()
        ));
    }

    @CommandHandler
    public void handle(UpdateBeneficiaireCommand command) {
        validateBeneficiaire(command.getNom(), command.getPrenom(), command.getRib(), command.getType());

        AggregateLifecycle.apply(new BeneficiaireUpdatedEvent(
                command.getId(),
                command.getNom().trim(),
                command.getPrenom().trim(),
                normalizeRib(command.getRib()),
                command.getType()
        ));
    }

    @EventSourcingHandler
    public void on(BeneficiaireCreatedEvent event) {
        this.id = event.getId();
        this.nom = event.getNom();
        this.prenom = event.getPrenom();
        this.rib = event.getRib();
        this.type = event.getType();
    }

    @EventSourcingHandler
    public void on(BeneficiaireUpdatedEvent event) {
        this.nom = event.getNom();
        this.prenom = event.getPrenom();
        this.rib = event.getRib();
        this.type = event.getType();
    }

    private void validateBeneficiaire(String nom, String prenom, String rib, TypeBeneficiaire type) {
        if (nom == null || nom.isBlank()) {
            throw new InvalidBeneficiaireException("Le nom du bénéficiaire est obligatoire.");
        }
        if (prenom == null || prenom.isBlank()) {
            throw new InvalidBeneficiaireException("Le prénom du bénéficiaire est obligatoire.");
        }
        if (type == null) {
            throw new InvalidBeneficiaireException("Le type de personne (PHYSIQUE ou MORALE) est obligatoire.");
        }
        if (!simulateRestRibValidation(rib)) {
            throw new InvalidBeneficiaireException("Le RIB fourni est invalide ou rejeté par le service de validation : " + rib);
        }
    }

    private String normalizeRib(String rib) {
        return rib.replaceAll("\\s+", "");
    }

    private boolean simulateRestRibValidation(String rib) {
        if (rib == null || rib.isBlank()) {
            return false;
        }
        String cleanedRib = normalizeRib(rib);
        if (!RIB_PATTERN.matcher(cleanedRib).matches()) {
            return false;
        }
        if (cleanedRib.startsWith("000")) {
            return false;
        }
        boolean allSameDigits = cleanedRib.chars().distinct().count() == 1;
        return !allSameDigits;
    }
}
