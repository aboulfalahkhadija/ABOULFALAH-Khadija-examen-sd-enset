package ma.enset.banking.beneficiaire.commonapi.events;

import lombok.AllArgsConstructor;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.NoArgsConstructor;
import ma.enset.banking.beneficiaire.commonapi.enums.TypeBeneficiaire;

@Getter
@NoArgsConstructor
@AllArgsConstructor
@EqualsAndHashCode
public class BeneficiaireUpdatedEvent {

    private String id;
    private String nom;
    private String prenom;
    private String rib;
    private TypeBeneficiaire type;
}
