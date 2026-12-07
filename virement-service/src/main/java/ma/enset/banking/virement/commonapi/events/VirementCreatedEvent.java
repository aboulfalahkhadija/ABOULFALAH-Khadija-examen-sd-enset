package ma.enset.banking.virement.commonapi.events;

import lombok.AllArgsConstructor;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.NoArgsConstructor;
import ma.enset.banking.virement.commonapi.enums.StatutVirement;
import ma.enset.banking.virement.commonapi.enums.TypeVirement;

import java.time.LocalDateTime;

@Getter
@NoArgsConstructor
@AllArgsConstructor
@EqualsAndHashCode
public class VirementCreatedEvent {

    private String id;
    private String beneficiaireId;
    private String ribCompteDebite;
    private double montant;
    private String description;
    private LocalDateTime date;
    private TypeVirement type;
    private StatutVirement statut;
}
