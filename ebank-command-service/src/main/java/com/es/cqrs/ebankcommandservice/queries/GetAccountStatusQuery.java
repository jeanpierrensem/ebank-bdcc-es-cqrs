package com.es.cqrs.ebankcommandservice.queries;

import lombok.AllArgsConstructor;
import lombok.Getter;

@AllArgsConstructor
@Getter
public class GetAccountStatusQuery {
    private final String id;
}
