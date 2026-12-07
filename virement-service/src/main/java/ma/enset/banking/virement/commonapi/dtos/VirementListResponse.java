package ma.enset.banking.virement.commonapi.dtos;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import ma.enset.banking.virement.query.entities.Virement;

import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class VirementListResponse {

    private List<Virement> items;
}
