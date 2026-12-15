package com.es.cqrs.ebankcommandservice.query.entity;

import com.es.cqrs.ebankcommandservice.events.AccountStatus;
import jakarta.persistence.*;
import lombok.*;

import java.util.Date;

@Entity
@Getter @Setter @AllArgsConstructor @NoArgsConstructor @Builder
public class Account {
    @Id
    @GeneratedValue
    private String id;
    private double balance;
    private Date createdAt ;
    @Enumerated(EnumType.STRING)
    private AccountStatus status;
    private String currency ;

}
