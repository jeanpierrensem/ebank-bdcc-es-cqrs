package com.es.cqrs.ebankcommandservice.query.controllers;

import com.es.cqrs.ebankcommandservice.events.AccountStatus;
import com.es.cqrs.ebankcommandservice.queries.GetAccountStatusQuery;
import com.es.cqrs.ebankcommandservice.queries.GetAllAccountsQuery;
import com.es.cqrs.ebankcommandservice.query.entity.Account;
import com.es.cqrs.ebankcommandservice.query.entity.AccountStatusResponseDTO;
import org.axonframework.messaging.responsetypes.ResponseTypes;
import org.axonframework.queryhandling.QueryGateway;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.concurrent.CompletableFuture;

@RestController
@RequestMapping("/query/accounts")
public class QueryAccountController {

    private final QueryGateway queryGateway;
    public QueryAccountController(QueryGateway queryGateway) {

        this.queryGateway = queryGateway;
    }

    @GetMapping("/all")
    public CompletableFuture<List<Account>> getAllAccounts() {
        return queryGateway.query(new GetAllAccountsQuery(), ResponseTypes.multipleInstancesOf(Account.class));
    }

    @GetMapping("/all/{id}")
    public CompletableFuture<AccountStatusResponseDTO> getAccountStatus(@PathVariable String id) {
        return queryGateway.query(new GetAccountStatusQuery(id), ResponseTypes.instanceOf(AccountStatusResponseDTO.class));
    }
}
