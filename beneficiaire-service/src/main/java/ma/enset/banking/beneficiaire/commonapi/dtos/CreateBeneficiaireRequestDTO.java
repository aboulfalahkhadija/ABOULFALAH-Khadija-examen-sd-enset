package ma.enset.banking.beneficiaire.commonapi.dtos;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import ma.enset.banking.beneficiaire.commonapi.enums.TypeBeneficiaire;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class CreateBeneficiaireRequestDTO {

    private String nom;
    private String prenom;
    private String rib;
    private TypeBeneficiaire type;
}
