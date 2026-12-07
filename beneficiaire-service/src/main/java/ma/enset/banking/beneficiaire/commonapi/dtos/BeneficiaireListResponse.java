package ma.enset.banking.beneficiaire.commonapi.dtos;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import ma.enset.banking.beneficiaire.query.entities.Beneficiaire;

import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class BeneficiaireListResponse {

    private List<Beneficiaire> items;
}
