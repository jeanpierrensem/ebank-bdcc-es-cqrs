package com.es.cqrs.ebankcommandservice.events;

import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public class AccountCreatedEvent {
    private String accountId;
    private double  initialBalance;
    private String currency;
    private AccountStatus status;
}
