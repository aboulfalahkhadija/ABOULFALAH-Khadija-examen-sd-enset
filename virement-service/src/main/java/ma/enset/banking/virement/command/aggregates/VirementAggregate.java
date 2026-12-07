package ma.enset.banking.virement.command.aggregates;

import lombok.NoArgsConstructor;
import ma.enset.banking.virement.commonapi.commands.CreateVirementCommand;
import ma.enset.banking.virement.commonapi.commands.UpdateVirementStatusCommand;
import ma.enset.banking.virement.commonapi.enums.StatutVirement;
import ma.enset.banking.virement.commonapi.enums.TypeVirement;
import ma.enset.banking.virement.commonapi.events.VirementCreatedEvent;
import ma.enset.banking.virement.commonapi.events.VirementStatusUpdatedEvent;
import ma.enset.banking.virement.commonapi.exceptions.InvalidStateTransitionException;
import ma.enset.banking.virement.commonapi.exceptions.InvalidVirementException;
import org.axonframework.commandhandling.CommandHandler;
import org.axonframework.eventsourcing.EventSourcingHandler;
import org.axonframework.modelling.command.AggregateIdentifier;
import org.axonframework.modelling.command.AggregateLifecycle;
import org.axonframework.spring.stereotype.Aggregate;

import java.time.LocalDateTime;
import java.util.EnumMap;
import java.util.EnumSet;
import java.util.Map;
import java.util.Set;
import java.util.regex.Pattern;

@Aggregate
@NoArgsConstructor
public class VirementAggregate {

    private static final double MIN_MONTANT_EXCLUSIF = 100.0;
    private static final double DEFAULT_SIMULATED_BALANCE = 20000.0;
    private static final Pattern RIB_PATTERN = Pattern.compile("^[0-9]{24}$");

    private static final Map<String, Double> SIMULATED_BALANCES = Map.of(
            "230780123456789012345678", 50000.0,
            "011780555666777888999000", 80000.0,
            "007780987654321098765432", 25000.0,
            "999000000000000000000001", 500.0
    );

    private static final Map<StatutVirement, Set<StatutVirement>> ALLOWED_TRANSITIONS =
            new EnumMap<>(StatutVirement.class);

    static {
        ALLOWED_TRANSITIONS.put(
                StatutVirement.PENDING,
                EnumSet.of(StatutVirement.EXECUTED, StatutVirement.REJECTED, StatutVirement.CANCELED)
        );
        ALLOWED_TRANSITIONS.put(StatutVirement.EXECUTED, EnumSet.noneOf(StatutVirement.class));
        ALLOWED_TRANSITIONS.put(StatutVirement.REJECTED, EnumSet.noneOf(StatutVirement.class));
        ALLOWED_TRANSITIONS.put(StatutVirement.CANCELED, EnumSet.noneOf(StatutVirement.class));
    }

    @AggregateIdentifier
    private String id;
    private String beneficiaireId;
    private String ribCompteDebite;
    private double montant;
    private String description;
    private LocalDateTime date;
    private TypeVirement type;
    private StatutVirement statut;

    @CommandHandler
    public VirementAggregate(CreateVirementCommand command) {
        if (command.getBeneficiaireId() == null || command.getBeneficiaireId().isBlank()) {
            throw new InvalidVirementException("L'identifiant du bénéficiaire est obligatoire.");
        }
        if (command.getRibCompteDebite() == null || !RIB_PATTERN.matcher(command.getRibCompteDebite().replaceAll("\\s+", "")).matches()) {
            throw new InvalidVirementException("Le RIB du compte débité doit contenir exactement 24 chiffres.");
        }
        if (command.getType() == null) {
            throw new InvalidVirementException("Le type de virement (NORMAL ou INSTANTANE) est obligatoire.");
        }
        if (command.getMontant() <= MIN_MONTANT_EXCLUSIF) {
            throw new InvalidVirementException("Le montant du virement doit être strictement supérieur à 100 DH.");
        }
        String normalizedRib = command.getRibCompteDebite().replaceAll("\\s+", "");
        if (!simulateBalanceCheck(normalizedRib, command.getMontant())) {
            throw new InvalidVirementException(
                    "Solde insuffisant sur le compte source " + normalizedRib + " pour couvrir le montant de " + command.getMontant() + " DH."
            );
        }

        LocalDateTime eventDate = command.getDate() != null ? command.getDate() : LocalDateTime.now();

        AggregateLifecycle.apply(new VirementCreatedEvent(
                command.getId(),
                command.getBeneficiaireId().trim(),
                normalizedRib,
                command.getMontant(),
                command.getDescription() != null ? command.getDescription().trim() : "",
                eventDate,
                command.getType(),
                StatutVirement.PENDING
        ));
    }

    @CommandHandler
    public void handle(UpdateVirementStatusCommand command) {
        validateStateTransition(this.statut, command.getStatut());

        AggregateLifecycle.apply(new VirementStatusUpdatedEvent(
                command.getId(),
                this.statut,
                command.getStatut()
        ));
    }

    @EventSourcingHandler
    public void on(VirementCreatedEvent event) {
        this.id = event.getId();
        this.beneficiaireId = event.getBeneficiaireId();
        this.ribCompteDebite = event.getRibCompteDebite();
        this.montant = event.getMontant();
        this.description = event.getDescription();
        this.date = event.getDate();
        this.type = event.getType();
        this.statut = event.getStatut();
    }

    @EventSourcingHandler
    public void on(VirementStatusUpdatedEvent event) {
        this.statut = event.getNouveauStatut();
    }

    private boolean simulateBalanceCheck(String ribCompteDebite, double montant) {
        double soldeDisponible = SIMULATED_BALANCES.getOrDefault(ribCompteDebite, DEFAULT_SIMULATED_BALANCE);
        return soldeDisponible >= montant;
    }

    private void validateStateTransition(StatutVirement currentStatus, StatutVirement targetStatus) {
        if (targetStatus == null) {
            throw new InvalidStateTransitionException("Le nouveau statut du virement est obligatoire.");
        }
        if (currentStatus == targetStatus) {
            throw new InvalidStateTransitionException("Le virement est déjà dans l'état " + currentStatus + ".");
        }
        Set<StatutVirement> allowed = ALLOWED_TRANSITIONS.getOrDefault(currentStatus, EnumSet.noneOf(StatutVirement.class));
        if (!allowed.contains(targetStatus)) {
            throw new InvalidStateTransitionException(
                    "Transition d'état interdite : impossible de passer de " + currentStatus + " à " + targetStatus + "."
            );
        }
    }
}
