package ma.enset.banking.virement.commonapi.commands;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import ma.enset.banking.virement.commonapi.enums.StatutVirement;
import org.axonframework.modelling.command.TargetAggregateIdentifier;

@Getter
@NoArgsConstructor
@AllArgsConstructor
public class UpdateVirementStatusCommand {

    @TargetAggregateIdentifier
    private String id;
    private StatutVirement statut;
}
