package com.barry.bourse.reactiveprojectbourse.repositories;

import com.barry.bourse.reactiveprojectbourse.models.Transaction;
import org.springframework.data.mongodb.repository.ReactiveMongoRepository;
import reactor.core.publisher.Flux;

public interface TransactionRepository extends ReactiveMongoRepository<Transaction, String> {

    Flux<Transaction> findByCompany_Id(String id);
}
