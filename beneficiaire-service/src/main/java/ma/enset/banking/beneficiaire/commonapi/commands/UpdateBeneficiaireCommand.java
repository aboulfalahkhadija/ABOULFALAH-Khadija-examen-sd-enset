package ma.enset.banking.beneficiaire.commonapi.commands;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import ma.enset.banking.beneficiaire.commonapi.enums.TypeBeneficiaire;
import org.axonframework.modelling.command.TargetAggregateIdentifier;

@Getter
@NoArgsConstructor
@AllArgsConstructor
public class UpdateBeneficiaireCommand {

    @TargetAggregateIdentifier
    private String id;
    private String nom;
    private String prenom;
    private String rib;
    private TypeBeneficiaire type;
}
