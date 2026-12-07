package ma.enset.banking.beneficiaire.command.aggregates;

import ma.enset.banking.beneficiaire.commonapi.commands.CreateBeneficiaireCommand;
import ma.enset.banking.beneficiaire.commonapi.enums.TypeBeneficiaire;
import ma.enset.banking.beneficiaire.commonapi.events.BeneficiaireCreatedEvent;
import ma.enset.banking.beneficiaire.commonapi.exceptions.InvalidBeneficiaireException;
import org.axonframework.test.aggregate.AggregateTestFixture;
import org.axonframework.test.aggregate.FixtureConfiguration;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.UUID;

class BeneficiaireAggregateTest {

    private FixtureConfiguration<BeneficiaireAggregate> fixture;

    @BeforeEach
    void setUp() {
        fixture = new AggregateTestFixture<>(BeneficiaireAggregate.class);
    }

    @Test
    void shouldCreateBeneficiairePhysiqueWithValidRib() {
        String id = UUID.randomUUID().toString();
        String rib = "230780123456789012345678";

        fixture.givenNoPriorActivity()
                .when(new CreateBeneficiaireCommand(id, "ABOULFALAH", "Khadija", rib, TypeBeneficiaire.PHYSIQUE))
                .expectSuccessfulHandlerExecution()
                .expectEvents(new BeneficiaireCreatedEvent(id, "ABOULFALAH", "Khadija", rib, TypeBeneficiaire.PHYSIQUE));
    }

    @Test
    void shouldCreateBeneficiaireMoraleWithValidRib() {
        String id = UUID.randomUUID().toString();
        String rib = "007780987654321098765432";

        fixture.givenNoPriorActivity()
                .when(new CreateBeneficiaireCommand(id, "MAHRACH", "Loubna", rib, TypeBeneficiaire.MORALE))
                .expectSuccessfulHandlerExecution()
                .expectEvents(new BeneficiaireCreatedEvent(id, "MAHRACH", "Loubna", rib, TypeBeneficiaire.MORALE));
    }

    @Test
    void shouldRejectBeneficiaireWithInvalidRibLength() {
        String id = UUID.randomUUID().toString();

        fixture.givenNoPriorActivity()
                .when(new CreateBeneficiaireCommand(id, "YOUSSFI", "Mohamed", "12345", TypeBeneficiaire.PHYSIQUE))
                .expectException(InvalidBeneficiaireException.class);
    }

    @Test
    void shouldRejectBeneficiaireWithBlacklistedRibPrefix() {
        String id = UUID.randomUUID().toString();
        String rejectedRib = "000780123456789012345678";

        fixture.givenNoPriorActivity()
                .when(new CreateBeneficiaireCommand(id, "YOUSSFI", "Mohamed", rejectedRib, TypeBeneficiaire.PHYSIQUE))
                .expectException(InvalidBeneficiaireException.class);
    }

    @Test
    void shouldRejectBeneficiaireWithBlankNom() {
        String id = UUID.randomUUID().toString();
        String rib = "011780555666777888999000";

        fixture.givenNoPriorActivity()
                .when(new CreateBeneficiaireCommand(id, "   ", "Mohamed", rib, TypeBeneficiaire.PHYSIQUE))
                .expectException(InvalidBeneficiaireException.class);
    }
}
