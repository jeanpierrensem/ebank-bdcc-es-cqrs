package com.es.cqrs.ebankcommandservice.controllers;

import com.es.cqrs.ebankcommandservice.commands.CreateAccountCommand;
import com.es.cqrs.ebankcommandservice.dto.CreateAccountRequestDTO;
import org.axonframework.commandhandling.gateway.CommandGateway;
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
    @ExceptionHandler(Exception.class)
    @ResponseStatus(HttpStatus.INTERNAL_SERVER_ERROR) // 500
    public String exceptionHandler(Exception exception){
        return exception.getMessage();
    }


}
