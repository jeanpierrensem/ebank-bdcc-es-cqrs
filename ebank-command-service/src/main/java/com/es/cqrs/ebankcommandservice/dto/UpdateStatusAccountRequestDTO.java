package com.es.cqrs.ebankcommandservice.dto;

import com.es.cqrs.ebankcommandservice.events.AccountStatus;
import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class UpdateStatusAccountRequestDTO {
    private String accountId;
    private AccountStatus status;
}
