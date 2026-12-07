package org.sid.beneficiaryservice.projections;

import lombok.RequiredArgsConstructor;
import org.axonframework.eventhandling.EventHandler;
import org.axonframework.queryhandling.QueryHandler;
import org.sid.beneficiaryservice.entities.BeneficiaryEntity;
import org.sid.beneficiaryservice.repositories.BeneficiaryRepository;
import org.sid.commonapi.events.BeneficiaryCreatedEvent;
import org.sid.commonapi.queries.GetAllBeneficiariesQuery;
import org.sid.commonapi.queries.GetBeneficiaryByIdQuery;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
@RequiredArgsConstructor
public class BeneficiaryProjection {

    private final BeneficiaryRepository repository;

    @EventHandler
    public void on(BeneficiaryCreatedEvent e) {
        if (repository.findByRib(e.rib()).isPresent()) {
            throw new IllegalStateException("Un bénéficiaire avec ce RIB existe déjà : " + e.rib());
        }
        repository.save(new BeneficiaryEntity(
                e.id(), e.firstName(), e.lastName(), e.rib(), e.personType()
        ));
    }

    @QueryHandler
    public List<BeneficiaryEntity> handle(GetAllBeneficiariesQuery q) {
        return repository.findAll();
    }

    @QueryHandler
    public BeneficiaryEntity handle(GetBeneficiaryByIdQuery q) {
        return repository.findById(q.id()).orElseThrow();
    }
}