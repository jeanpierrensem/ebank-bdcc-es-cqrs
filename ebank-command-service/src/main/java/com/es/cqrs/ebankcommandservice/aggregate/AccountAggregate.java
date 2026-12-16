package com.es.cqrs.ebankcommandservice.aggregate;

import com.es.cqrs.ebankcommandservice.commands.CreateAccountCommand;
import com.es.cqrs.ebankcommandservice.commands.CreditAccountCommand;
import com.es.cqrs.ebankcommandservice.commands.DebitAccountCommand;
import com.es.cqrs.ebankcommandservice.commands.UpdateStatusAccountCommand;
import com.es.cqrs.ebankcommandservice.events.*;
import lombok.extern.slf4j.Slf4j;
import org.axonframework.commandhandling.CommandHandler;
import org.axonframework.eventsourcing.EventSourcingHandler;
import org.axonframework.modelling.command.AggregateIdentifier;
import org.axonframework.modelling.command.AggregateLifecycle;
import org.axonframework.spring.stereotype.Aggregate;

/**
 * L'Aggregate Command Processing est la fonction de décision : il
 * contient les règles métier à vérifier avant d'accepter une commande
 */

@Aggregate
@Slf4j
public class AccountAggregate {

    @AggregateIdentifier
    private String accountId;
    private double balance;
    private String currency;
    private AccountStatus status;

    //constructeur vide obligatoire pour Axon
    public AccountAggregate() {}

    @CommandHandler
    public AccountAggregate(CreateAccountCommand command) {
        log.info("========================== Command side : CreateAccountCommand received ================================");
        //adding business logic here
        if(command.getInitialBalance() < 0) {
            throw new IllegalArgumentException("initial balance cannot be negative");
        }
        //emit an event toward event store
        AggregateLifecycle.apply(new AccountCreatedEvent(
                command.getId(),
                command.getInitialBalance(),
                command.getCurrency(),
                AccountStatus.CREATED));

        //emit an event toward event store
        AggregateLifecycle.apply(new AccountActivatedEvent(
                command.getId(),
                AccountStatus.ACTIVATED));


    }


    // fonction d'évolution : mute l'état de l'application
    @EventSourcingHandler
    public void on(AccountCreatedEvent event){
        log.info("========================== Command side : AccountCreatedEvent received ================================");
        this.accountId = event.getAccountId();
        this.balance = event.getInitialBalance();
        this.currency = event.getCurrency();
        this.status = event.getStatus();
    }
    @EventSourcingHandler
    public void on(AccountActivatedEvent event){
        log.info("========================== Command side : AccountActivatedEvent received ================================");
        this.accountId = event.getAccountId();
        this.status = event.getStatus();
    }



    //credit account
    @CommandHandler
    public void handle(CreditAccountCommand command) {
        log.info("========================== Command side : CreditAccountCommand received ================================");
        //adding business logic here
        if(!status.equals(AccountStatus.ACTIVATED)) {
            throw new IllegalArgumentException("credit account is not activated");
        }
        if(command.getAmount() < 0) {
            throw new IllegalArgumentException("initial balance cannot be negative");
        }

        //Emit an event toward event store
        AggregateLifecycle.apply(new AccountCreditedEvent(
                command.getId(),
                command.getAmount(),
                command.getCurrency()));
    }
    // fonction d'évolution : mute l'état de l'application
    @EventSourcingHandler
    public void on(AccountCreditedEvent event){
        log.info("========================== Command side : AccountCreditedEvent received ================================");
        this.accountId = event.getAccountId();
        this.balance += event.getAmount();
        this.currency = event.getCurrency();
    }



    //debit account
    @CommandHandler
    public void handle(DebitAccountCommand command) {
        log.info("========================== Command side : DebitAccountCommand received ================================");
        //adding business logic here
        if(!status.equals(AccountStatus.ACTIVATED)) {
            throw new IllegalArgumentException(" Account" + command.getId() + " is not activated");
        }
        if(command.getAmount() < 0) {
            throw new IllegalArgumentException("initial balance cannot be negative");
        }
        if (command.getAmount() > balance) {
            throw new IllegalArgumentException("initial balance cannot be greater than balance");
        }

        //Emit an event toward event store
        AggregateLifecycle.apply(new AccountDebitedEvent(
                command.getId(),
                command.getAmount(),
                command.getCurrency()));
    }
    // fonction d'évolution : mute l'état de l'application
    @EventSourcingHandler
    public void on(AccountDebitedEvent event){
        log.info("========================== Command side : AccountDebitedEvent received ================================");
        this.accountId = event.getAccountId();
        this.balance -= event.getAmount();
        this.currency = event.getCurrency();
    }


    //debit account
    @CommandHandler
    public void handle(UpdateStatusAccountCommand command) {
        log.info("========================== Command side : UpdateStatusAccountCommand received ================================");
        //adding business logic here
        if(status.equals(command.getStatus())) {
            throw new IllegalArgumentException("Account " + command.getId() + " already " + command.getStatus());
        }


        //Emit an event toward event store
        AggregateLifecycle.apply(new AccountStatusUpdatedEvent(
                command.getId(),
                command.getStatus()));
    }
    // fonction d'évolution : mute l'état de l'application
    @EventSourcingHandler
    public void on(AccountStatusUpdatedEvent event){
        log.info("========================== Command side : AccountStatusUpdatedEvent received ================================");
        this.accountId = event.getAccountId();
        this.status = event.getStatus();
    }


}
