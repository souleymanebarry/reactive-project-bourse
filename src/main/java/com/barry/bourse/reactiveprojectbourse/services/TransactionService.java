package com.barry.bourse.reactiveprojectbourse.services;

import com.barry.bourse.reactiveprojectbourse.models.Transaction;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

public interface TransactionService  {

    Flux<Transaction> findAllTransactions();

    Mono<Transaction> findTransactionById(String id);

    Mono<Void> deleteTransactionById(String id);

    Mono<Transaction> saveTransaction(Transaction transaction);

    Mono<Transaction> updateTransaction(String id, Transaction transaction);

    Flux<Transaction> transactionsByCompany(String id);

    Flux<Transaction> streamsTransactionsByCompany(String id);
}
