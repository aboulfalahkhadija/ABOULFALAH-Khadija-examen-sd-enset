package ma.enset.banking.virement.commonapi.queries;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import ma.enset.banking.virement.commonapi.enums.StatutVirement;

@Getter
@NoArgsConstructor
@AllArgsConstructor
public class GetVirementsByStatutQuery {

    private StatutVirement statut;
}
