package org.sid.beneficiaryservice.entities;

import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Id;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.sid.commonapi.enums.PersonType;

@Entity
@Data
@NoArgsConstructor
@AllArgsConstructor
public class BeneficiaryEntity {
    @Id
    private String id;
    private String firstName;
    private String lastName;
    private String rib;

    @Enumerated(EnumType.STRING)
    private PersonType personType;
}