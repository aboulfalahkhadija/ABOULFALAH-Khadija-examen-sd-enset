package ma.enset.banking.virement.commonapi.dtos;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import ma.enset.banking.virement.commonapi.enums.TypeVirement;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class CreateVirementRequestDTO {

    private String beneficiaireId;
    private String ribCompteDebite;
    private double montant;
    private String description;
    private TypeVirement type;
}
