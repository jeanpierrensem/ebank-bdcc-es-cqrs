package com.es.cqrs.ebankcommandservice.query.handlers;

import com.es.cqrs.ebankcommandservice.events.AccountStatus;
import com.es.cqrs.ebankcommandservice.queries.GetAccountStatusQuery;
import com.es.cqrs.ebankcommandservice.queries.GetAllAccountsQuery;
import com.es.cqrs.ebankcommandservice.query.entity.Account;
import com.es.cqrs.ebankcommandservice.query.entity.AccountOperation;
import com.es.cqrs.ebankcommandservice.query.entity.AccountStatusResponseDTO;
import com.es.cqrs.ebankcommandservice.query.repository.AccountRepository;
import com.es.cqrs.ebankcommandservice.query.repository.OperationRepository;
import org.axonframework.queryhandling.QueryHandler;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
public class AccountQueryHandler {
    private final AccountRepository accountRepository;
    private final OperationRepository operationRepository;

    public AccountQueryHandler(AccountRepository accountRepository, OperationRepository operationRepository) {
        this.accountRepository = accountRepository;
        this.operationRepository = operationRepository;
    }

    @QueryHandler
    public List<Account> on(GetAllAccountsQuery query) {
        return accountRepository.findAll();
    }

    @QueryHandler
    public AccountStatusResponseDTO on(GetAccountStatusQuery query) {
        Account account = accountRepository.findById(query.getId()).get();
        List<AccountOperation> byAccountId = operationRepository.findByAccountId(query.getId());
       return  new AccountStatusResponseDTO(account, byAccountId);
    }

}
