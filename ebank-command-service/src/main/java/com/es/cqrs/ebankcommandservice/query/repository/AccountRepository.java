package com.es.cqrs.ebankcommandservice.query.repository;

import com.es.cqrs.ebankcommandservice.query.entity.Account;
import org.springframework.data.jpa.repository.JpaRepository;

public interface AccountRepository extends JpaRepository<Account,String> {
}
