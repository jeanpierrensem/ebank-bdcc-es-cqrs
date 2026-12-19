package com.es.cqrs.ebankcommandservice.query.entity;

import java.util.List;

public record AccountStatusResponseDTO(
        Account account, List<AccountOperation> operations
) {
}
