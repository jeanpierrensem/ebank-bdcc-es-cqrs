package com.es.cqrs.ebankcommandservice.query.handlers;

import com.es.cqrs.ebankcommandservice.events.*;
import com.es.cqrs.ebankcommandservice.query.entity.Account;
import com.es.cqrs.ebankcommandservice.query.entity.AccountOperation;
import com.es.cqrs.ebankcommandservice.query.entity.OperationType;
import com.es.cqrs.ebankcommandservice.query.repository.OperationRepository;
import com.es.cqrs.ebankcommandservice.query.repository.AccountRepository;
import lombok.extern.slf4j.Slf4j;
import org.axonframework.eventhandling.EventHandler;
import org.axonframework.eventhandling.EventMessage;
import org.axonframework.queryhandling.QueryUpdateEmitter;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Optional;

@Component
@Slf4j
public class AccountEventHandler {
    private final AccountRepository accountRepository;
    private final OperationRepository  operationRepository;
    private final QueryUpdateEmitter queryUpdateEmitter;

    public AccountEventHandler(AccountRepository accountRepository, OperationRepository operationRepository, QueryUpdateEmitter queryUpdateEmitter) {
        this.accountRepository = accountRepository;
        this.operationRepository = operationRepository;
        this.queryUpdateEmitter = queryUpdateEmitter;
    }

    @EventHandler
    public void on(AccountCreatedEvent event, EventMessage eventMessage) {
        log.info("========================== Query side : AccountCreatedEvent received ================================");
        Account account = Account.builder()
                .id(event.getAccountId())
                .balance(event.getInitialBalance())
                .currency(event.getCurrency())
                .createdAt(eventMessage.getTimestamp())
                .status(event.getStatus())
                .build();
        accountRepository.save(account);


    }

    @EventHandler
    public void on(AccountActivatedEvent event) {
        log.info("========================== Query side : AccountActivatedEvent received ================================");

        Account byAccountId = accountRepository.findById(event.getAccountId()).get();
        byAccountId.setStatus(AccountStatus.ACTIVATED);
        accountRepository.save(byAccountId);


    }


    @EventHandler
    public void on(AccountStatusUpdatedEvent event) {
        log.info("========================== Query side : AccountStatusUpdatedEvent received ================================");

        Account byAccountId = accountRepository.findById(event.getAccountId()).get();
        byAccountId.setStatus(event.getStatus());
        accountRepository.save(byAccountId);


    }


    @EventHandler
    public void on(AccountDebitedEvent event, EventMessage eventMessage) {
        log.info("========================== Query side : AccountDebitedEvent received ================================");

        Account byAccountId = accountRepository.findById(event.getAccountId()).get();

        AccountOperation operation = AccountOperation.builder()
                .account(byAccountId)
                .amount(event.getAmount())
                .date(eventMessage.getTimestamp())
                .type(OperationType.DEBIT)
                .build();

        operationRepository.save(operation);
        byAccountId.setBalance(byAccountId.getBalance() - event.getAmount());
        accountRepository.save(byAccountId);
        queryUpdateEmitter.emit(e->true, operation);


    }

    @EventHandler
    public void on(AccountCreditedEvent event, EventMessage eventMessage) {
        log.info("========================== Query side : AccountCreditedEvent received ================================");
        Account byAccountId = accountRepository.findById(event.getAccountId()).get();

        AccountOperation operation = AccountOperation.builder()
                .account(byAccountId)
                .amount(event.getAmount())
                .date(eventMessage.getTimestamp())
                .type(OperationType.CREDIT)
                .build();

        operationRepository.save(operation);
        byAccountId.setBalance(byAccountId.getBalance() + event.getAmount());
        accountRepository.save(byAccountId);
        queryUpdateEmitter.emit(e->true, operation);



    }
}
