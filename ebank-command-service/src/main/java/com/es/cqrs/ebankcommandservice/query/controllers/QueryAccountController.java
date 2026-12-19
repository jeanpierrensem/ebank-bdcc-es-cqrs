package com.es.cqrs.ebankcommandservice.query.controllers;

import com.es.cqrs.ebankcommandservice.events.AccountStatus;
import com.es.cqrs.ebankcommandservice.queries.GetAccountStatusQuery;
import com.es.cqrs.ebankcommandservice.queries.GetAllAccountsQuery;
import com.es.cqrs.ebankcommandservice.queries.WatchEventQuery;
import com.es.cqrs.ebankcommandservice.query.entity.Account;
import com.es.cqrs.ebankcommandservice.query.entity.AccountOperation;
import com.es.cqrs.ebankcommandservice.query.entity.AccountStatusResponseDTO;
import org.axonframework.messaging.responsetypes.ResponseTypes;
import org.axonframework.queryhandling.QueryGateway;
import org.axonframework.queryhandling.SubscriptionQueryResult;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import reactor.core.publisher.Flux;

import java.awt.*;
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

    @GetMapping(value = "/watch/{accountId}", produces = MediaType.TEXT_EVENT_STREAM_VALUE)
    public Flux<AccountOperation> watch(@PathVariable("accountId") String id) {
        SubscriptionQueryResult<AccountOperation, AccountOperation> result = queryGateway.subscriptionQuery(new WatchEventQuery(id), ResponseTypes.instanceOf(AccountOperation.class),
                ResponseTypes.instanceOf(AccountOperation.class)
        );
        return result.initialResult().concatWith(result.updates());
    }
}
