package com.es.cqrs.ebankcommandservice.query.repository;

import com.es.cqrs.ebankcommandservice.query.entity.AccountOperation;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface AccountOperationRepository extends JpaRepository<AccountOperation, String> {
  List<AccountOperation> findByAccountId(String accountId);
}
