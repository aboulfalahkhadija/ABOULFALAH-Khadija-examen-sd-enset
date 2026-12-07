package ma.enset.banking.virement.query.entities;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Id;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import ma.enset.banking.virement.commonapi.enums.StatutVirement;
import ma.enset.banking.virement.commonapi.enums.TypeVirement;

import java.time.LocalDateTime;

@Entity
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Virement {

    @Id
    private String id;

    @Column(nullable = false)
    private String beneficiaireId;

    @Column(nullable = false, length = 24)
    private String ribCompteDebite;

    @Column(nullable = false)
    private double montant;

    private String description;

    @Column(nullable = false)
    private LocalDateTime date;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private TypeVirement type;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private StatutVirement statut;
}
