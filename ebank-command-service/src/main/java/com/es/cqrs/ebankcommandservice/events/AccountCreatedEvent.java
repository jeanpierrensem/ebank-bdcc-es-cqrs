package com.es.cqrs.ebankcommandservice.events;


public class AccountCreatedEvent {
    private String accountId;
    private String initialBalance;
    private String currency;
    private AccountStatus status;
}
