package com.es.cqrs.ebankcommandservice.query.entity;

import jakarta.persistence.*;
import lombok.*;

import java.util.Date;

@Entity
@Getter @Setter @AllArgsConstructor @NoArgsConstructor @Builder
public class AccountOperation {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private String id ;
    private double amount;
    private Date date;
    @Enumerated(EnumType.STRING)
    private OperationType type ;
    @ManyToOne(fetch = FetchType.LAZY)
    private Account account ;
}
