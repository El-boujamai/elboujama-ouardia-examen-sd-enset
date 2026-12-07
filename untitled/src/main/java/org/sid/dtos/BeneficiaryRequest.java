package org.sid.commonapi.dtos;

import org.sid.commonapi.enums.PersonType;

public record BeneficiaryRequest(
        String firstName,
        String lastName,
        String rib,
        PersonType personType
) {}