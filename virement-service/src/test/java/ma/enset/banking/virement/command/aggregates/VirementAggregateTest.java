package ma.enset.banking.virement.command.aggregates;

import ma.enset.banking.virement.commonapi.commands.CreateVirementCommand;
import ma.enset.banking.virement.commonapi.commands.UpdateVirementStatusCommand;
import ma.enset.banking.virement.commonapi.enums.StatutVirement;
import ma.enset.banking.virement.commonapi.enums.TypeVirement;
import ma.enset.banking.virement.commonapi.events.VirementCreatedEvent;
import ma.enset.banking.virement.commonapi.events.VirementStatusUpdatedEvent;
import ma.enset.banking.virement.commonapi.exceptions.InvalidStateTransitionException;
import ma.enset.banking.virement.commonapi.exceptions.InvalidVirementException;
import org.axonframework.test.aggregate.AggregateTestFixture;
import org.axonframework.test.aggregate.FixtureConfiguration;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;
import java.util.UUID;

class VirementAggregateTest {

    private static final String RIB_KHADIJA = "230780123456789012345678";
    private static final String RIB_FAIBLE_SOLDE = "999000000000000000000001";

    private FixtureConfiguration<VirementAggregate> fixture;

    @BeforeEach
    void setUp() {
        fixture = new AggregateTestFixture<>(VirementAggregate.class);
    }

    @Test
    void shouldCreateVirementWhenRulesAreSatisfied() {
        String id = UUID.randomUUID().toString();
        String beneficiaireId = "ben-youssfi-001";
        LocalDateTime now = LocalDateTime.of(2026, 12, 7, 10, 0);

        fixture.givenNoPriorActivity()
                .when(new CreateVirementCommand(
                        id, beneficiaireId, RIB_KHADIJA, 2500.0,
                        "Virement loyer mensuel", now, TypeVirement.INSTANTANE))
                .expectSuccessfulHandlerExecution()
                .expectEvents(new VirementCreatedEvent(
                        id, beneficiaireId, RIB_KHADIJA, 2500.0,
                        "Virement loyer mensuel", now, TypeVirement.INSTANTANE, StatutVirement.PENDING));
    }

    @Test
    void shouldRejectVirementWhenAmountIsEqualTo100() {
        String id = UUID.randomUUID().toString();

        fixture.givenNoPriorActivity()
                .when(new CreateVirementCommand(
                        id, "ben-001", RIB_KHADIJA, 100.0,
                        "Montant limite", LocalDateTime.now(), TypeVirement.NORMAL))
                .expectException(InvalidVirementException.class);
    }

    @Test
    void shouldRejectVirementWhenBalanceIsInsufficient() {
        String id = UUID.randomUUID().toString();

        fixture.givenNoPriorActivity()
                .when(new CreateVirementCommand(
                        id, "ben-001", RIB_FAIBLE_SOLDE, 1500.0,
                        "Montant superieur au solde", LocalDateTime.now(), TypeVirement.NORMAL))
                .expectException(InvalidVirementException.class);
    }

    @Test
    void shouldTransitionFromPendingToExecuted() {
        String id = UUID.randomUUID().toString();
        LocalDateTime now = LocalDateTime.of(2026, 12, 7, 10, 0);

        fixture.given(new VirementCreatedEvent(
                        id, "ben-mahrach-001", RIB_KHADIJA, 1200.0,
                        "Facture", now, TypeVirement.NORMAL, StatutVirement.PENDING))
                .when(new UpdateVirementStatusCommand(id, StatutVirement.EXECUTED))
                .expectSuccessfulHandlerExecution()
                .expectEvents(new VirementStatusUpdatedEvent(id, StatutVirement.PENDING, StatutVirement.EXECUTED));
    }

    @Test
    void shouldTransitionFromPendingToRejected() {
        String id = UUID.randomUUID().toString();
        LocalDateTime now = LocalDateTime.of(2026, 12, 7, 10, 0);

        fixture.given(new VirementCreatedEvent(
                        id, "ben-mahrach-001", RIB_KHADIJA, 1200.0,
                        "Facture", now, TypeVirement.NORMAL, StatutVirement.PENDING))
                .when(new UpdateVirementStatusCommand(id, StatutVirement.REJECTED))
                .expectSuccessfulHandlerExecution()
                .expectEvents(new VirementStatusUpdatedEvent(id, StatutVirement.PENDING, StatutVirement.REJECTED));
    }

    @Test
    void shouldTransitionFromPendingToCanceled() {
        String id = UUID.randomUUID().toString();
        LocalDateTime now = LocalDateTime.of(2026, 12, 7, 10, 0);

        fixture.given(new VirementCreatedEvent(
                        id, "ben-mahrach-001", RIB_KHADIJA, 1200.0,
                        "Facture", now, TypeVirement.NORMAL, StatutVirement.PENDING))
                .when(new UpdateVirementStatusCommand(id, StatutVirement.CANCELED))
                .expectSuccessfulHandlerExecution()
                .expectEvents(new VirementStatusUpdatedEvent(id, StatutVirement.PENDING, StatutVirement.CANCELED));
    }

    @Test
    void shouldRejectTransitionFromExecutedToCanceled() {
        String id = UUID.randomUUID().toString();
        LocalDateTime now = LocalDateTime.of(2026, 12, 7, 10, 0);

        fixture.given(
                        new VirementCreatedEvent(
                                id, "ben-001", RIB_KHADIJA, 1200.0,
                                "Facture", now, TypeVirement.INSTANTANE, StatutVirement.PENDING),
                        new VirementStatusUpdatedEvent(id, StatutVirement.PENDING, StatutVirement.EXECUTED))
                .when(new UpdateVirementStatusCommand(id, StatutVirement.CANCELED))
                .expectException(InvalidStateTransitionException.class);
    }

    @Test
    void shouldRejectTransitionFromCanceledToExecuted() {
        String id = UUID.randomUUID().toString();
        LocalDateTime now = LocalDateTime.of(2026, 12, 7, 10, 0);

        fixture.given(
                        new VirementCreatedEvent(
                                id, "ben-001", RIB_KHADIJA, 1200.0,
                                "Facture", now, TypeVirement.NORMAL, StatutVirement.PENDING),
                        new VirementStatusUpdatedEvent(id, StatutVirement.PENDING, StatutVirement.CANCELED))
                .when(new UpdateVirementStatusCommand(id, StatutVirement.EXECUTED))
                .expectException(InvalidStateTransitionException.class);
    }
}
