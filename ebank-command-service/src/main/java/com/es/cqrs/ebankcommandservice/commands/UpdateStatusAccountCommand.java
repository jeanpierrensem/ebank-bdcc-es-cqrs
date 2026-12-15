package com.es.cqrs.ebankcommandservice.commands;


import com.es.cqrs.ebankcommandservice.events.AccountStatus;
import lombok.AllArgsConstructor;
import lombok.Getter;
import org.axonframework.modelling.command.TargetAggregateIdentifier;

@Getter
@AllArgsConstructor
public class UpdateStatusAccountCommand {
    @TargetAggregateIdentifier
    private String id;
    private AccountStatus status;
}
