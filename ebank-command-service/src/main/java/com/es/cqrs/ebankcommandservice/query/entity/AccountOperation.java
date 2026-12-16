package com.es.cqrs.ebankcommandservice.query.entity;

import jakarta.persistence.*;
import lombok.*;

import java.time.Instant;
import java.util.Date;

@Entity
@Getter @Setter @AllArgsConstructor @NoArgsConstructor @Builder
public class AccountOperation {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private long  id ;
    private double amount;
    private Instant date;
    @Enumerated(EnumType.STRING)
    private OperationType type ;
    @ManyToOne
    private Account account ;
}
