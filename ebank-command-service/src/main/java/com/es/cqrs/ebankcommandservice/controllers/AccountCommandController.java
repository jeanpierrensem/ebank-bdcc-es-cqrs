package com.es.cqrs.ebankcommandservice.controllers;

import com.es.cqrs.ebankcommandservice.commands.CreateAccountCommand;
import com.es.cqrs.ebankcommandservice.commands.CreditAccountCommand;
import com.es.cqrs.ebankcommandservice.commands.DebitAccountCommand;
import com.es.cqrs.ebankcommandservice.commands.UpdateStatusAccountCommand;
import com.es.cqrs.ebankcommandservice.dto.CreateAccountRequestDTO;
import com.es.cqrs.ebankcommandservice.dto.CreditAccountRequestDTO;
import com.es.cqrs.ebankcommandservice.dto.DebitAccountRequestDTO;
import com.es.cqrs.ebankcommandservice.dto.UpdateStatusAccountRequestDTO;
import org.axonframework.commandhandling.gateway.CommandGateway;
import org.axonframework.queryhandling.QueryUpdateEmitter;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;
import java.util.concurrent.CompletableFuture;

@RestController
@RequestMapping("/commandes/accounts")
public class AccountCommandController {
    private final CommandGateway commandGateway;
    public AccountCommandController(CommandGateway commandGateway) {
        this.commandGateway = commandGateway;

    }

    @PostMapping("/create")
    public CompletableFuture<String> createAccount(@RequestBody  CreateAccountRequestDTO createAccountRequestDTO){
        // dispatch de la commande sur le command bus
      return commandGateway.send(new CreateAccountCommand(
              UUID.randomUUID().toString(),
              createAccountRequestDTO.getInitialBalance(),
              createAccountRequestDTO.getCurrency()
      ));

    }

    @PostMapping("/credit")
    public CompletableFuture<String> creditAccount(@RequestBody CreditAccountRequestDTO creditAccountRequestDTO){
        // dispatch de la commande sur le command bus
        return commandGateway.send(new CreditAccountCommand(
                creditAccountRequestDTO.getAccountId(),
                creditAccountRequestDTO.getAmount(),
                creditAccountRequestDTO.getCurrency()
        ));

    }

    @PostMapping("/debit")
    public CompletableFuture<String> debitAccount(@RequestBody DebitAccountRequestDTO debitAccountRequestDTO){
        // dispatch de la commande sur le command bus
        return commandGateway.send(new DebitAccountCommand(
                debitAccountRequestDTO.getAccountId(),
                debitAccountRequestDTO.getAmount(),
                debitAccountRequestDTO.getCurrency()
        ));
    }

    @PutMapping("/updatestatus")
    public CompletableFuture<String> suspendAccount(@RequestBody UpdateStatusAccountRequestDTO updateStatusAccountRequestDTO){
        // dispatch de la commande sur le command bus
        return commandGateway.send(new UpdateStatusAccountCommand(
                updateStatusAccountRequestDTO.getAccountId(),
                updateStatusAccountRequestDTO.getStatus()
        ));
    }

    @ExceptionHandler(Exception.class)
    @ResponseStatus(HttpStatus.INTERNAL_SERVER_ERROR) // 500
    public String exceptionHandler(Exception exception){
        return exception.getMessage();
    }

}
