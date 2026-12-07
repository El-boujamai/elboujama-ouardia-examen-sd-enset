package org.sid.beneficiaryservice.aggregates;

import lombok.NoArgsConstructor;
import org.axonframework.commandhandling.CommandHandler;
import org.axonframework.eventsourcing.EventSourcingHandler;
import org.axonframework.modelling.command.AggregateIdentifier;
import org.axonframework.modelling.command.AggregateLifecycle;
import org.axonframework.spring.stereotype.Aggregate;
import org.sid.beneficiaryservice.exceptions.InvalidRibException;
import org.sid.commonapi.commands.CreateBeneficiaryCommand;
import org.sid.commonapi.enums.PersonType;
import org.sid.commonapi.events.BeneficiaryCreatedEvent;

import java.math.BigInteger;

@Aggregate
@NoArgsConstructor
public class BeneficiaryAggregate {

    @AggregateIdentifier
    private String id;
    private String firstName;
    private String lastName;
    private String rib;
    private PersonType personType;

    @CommandHandler
    public BeneficiaryAggregate(CreateBeneficiaryCommand cmd) {
        if (cmd.firstName() == null || cmd.firstName().isBlank()
                || cmd.lastName() == null || cmd.lastName().isBlank()) {
            throw new IllegalArgumentException("Nom et prénom obligatoires");
        }
        if (cmd.personType() == null) {
            throw new IllegalArgumentException("Type de personne obligatoire");
        }
        if (!isRibValid(cmd.rib())) {
            throw new InvalidRibException("RIB invalide : " + cmd.rib());
        }

        AggregateLifecycle.apply(new BeneficiaryCreatedEvent(
                cmd.id(), cmd.firstName(), cmd.lastName(), cmd.rib(), cmd.personType()
        ));
    }

    @EventSourcingHandler
    public void on(BeneficiaryCreatedEvent e) {
        this.id = e.id();
        this.firstName = e.firstName();
        this.lastName = e.lastName();
        this.rib = e.rib();
        this.personType = e.personType();
    }

    private boolean isRibValid(String rib) {
        if (rib == null || !rib.matches("\\d{24}")) {
            return false;
        }
        String bank = rib.substring(0, 3);
        String city = rib.substring(3, 6);
        String account = rib.substring(6, 22);
        int key = Integer.parseInt(rib.substring(22));
        BigInteger n = new BigInteger(bank + city + account + "00");
        int computed = 97 - n.mod(BigInteger.valueOf(97)).intValue();
        return computed == key;
    }
}