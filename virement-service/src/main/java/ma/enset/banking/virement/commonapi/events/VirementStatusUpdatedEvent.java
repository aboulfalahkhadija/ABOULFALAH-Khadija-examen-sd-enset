package ma.enset.banking.virement.commonapi.events;

import lombok.AllArgsConstructor;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.NoArgsConstructor;
import ma.enset.banking.virement.commonapi.enums.StatutVirement;

@Getter
@NoArgsConstructor
@AllArgsConstructor
@EqualsAndHashCode
public class VirementStatusUpdatedEvent {

    private String id;
    private StatutVirement ancienStatut;
    private StatutVirement nouveauStatut;
}
