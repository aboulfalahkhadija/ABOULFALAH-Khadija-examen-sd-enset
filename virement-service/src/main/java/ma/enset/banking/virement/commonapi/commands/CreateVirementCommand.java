package ma.enset.banking.virement.commonapi.commands;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import ma.enset.banking.virement.commonapi.enums.TypeVirement;
import org.axonframework.modelling.command.TargetAggregateIdentifier;

import java.time.LocalDateTime;

@Getter
@NoArgsConstructor
@AllArgsConstructor
public class CreateVirementCommand {

    @TargetAggregateIdentifier
    private String id;
    private String beneficiaireId;
    private String ribCompteDebite;
    private double montant;
    private String description;
    private LocalDateTime date;
    private TypeVirement type;
}
