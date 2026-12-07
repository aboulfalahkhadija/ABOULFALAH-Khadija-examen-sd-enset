package ma.enset.banking.virement.commonapi.queries;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Getter
@NoArgsConstructor
@AllArgsConstructor
public class GetVirementsByBeneficiaireIdQuery {

    private String beneficiaireId;
}
