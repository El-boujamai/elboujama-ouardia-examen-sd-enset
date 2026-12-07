package org.sid.beneficiaryservice.repositories;

import org.sid.beneficiaryservice.entities.BeneficiaryEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface BeneficiaryRepository extends JpaRepository<BeneficiaryEntity, String> {
    Optional<BeneficiaryEntity> findByRib(String rib);
}