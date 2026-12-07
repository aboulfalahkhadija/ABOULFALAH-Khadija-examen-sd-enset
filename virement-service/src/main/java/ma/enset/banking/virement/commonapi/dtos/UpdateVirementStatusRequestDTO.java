package ma.enset.banking.virement.commonapi.dtos;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import ma.enset.banking.virement.commonapi.enums.StatutVirement;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class UpdateVirementStatusRequestDTO {

    private StatutVirement statut;
}
