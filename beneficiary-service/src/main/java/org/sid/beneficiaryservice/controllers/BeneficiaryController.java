package org.sid.beneficiaryservice.controllers;

import lombok.RequiredArgsConstructor;
import org.axonframework.commandhandling.gateway.CommandGateway;
import org.axonframework.messaging.responsetypes.ResponseTypes;
import org.axonframework.queryhandling.QueryGateway;
import org.sid.beneficiaryservice.entities.BeneficiaryEntity;
import org.sid.beneficiaryservice.exceptions.InvalidRibException;
import org.sid.commonapi.commands.CreateBeneficiaryCommand;
import org.sid.commonapi.dtos.BeneficiaryRequest;
import org.sid.commonapi.queries.GetAllBeneficiariesQuery;
import org.sid.commonapi.queries.GetBeneficiaryByIdQuery;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;
import java.util.concurrent.CompletableFuture;

@RestController
@RequestMapping("/api/beneficiaries")
@RequiredArgsConstructor
public class BeneficiaryController {

    private final CommandGateway commandGateway;
    private final QueryGateway queryGateway;

    @PostMapping
    public CompletableFuture<String> create(@RequestBody BeneficiaryRequest r) {
        return commandGateway.send(new CreateBeneficiaryCommand(
                UUID.randomUUID().toString(),
                r.firstName(),
                r.lastName(),
                r.rib(),
                r.personType()
        ));
    }

    @GetMapping
    public CompletableFuture<List<BeneficiaryEntity>> all() {
        return queryGateway.query(
                new GetAllBeneficiariesQuery(),
                ResponseTypes.multipleInstancesOf(BeneficiaryEntity.class)
        );
    }

    @GetMapping("/{id}")
    public CompletableFuture<BeneficiaryEntity> byId(@PathVariable String id) {
        return queryGateway.query(
                new GetBeneficiaryByIdQuery(id),
                BeneficiaryEntity.class
        );
    }

    @ExceptionHandler({IllegalArgumentException.class, IllegalStateException.class, InvalidRibException.class})
    public ResponseEntity<String> handleBadRequest(RuntimeException ex) {
        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(ex.getMessage());
    }
}