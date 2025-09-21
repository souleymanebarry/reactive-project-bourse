package com.barry.bourse.reactiveprojectbourse.services.impl;

import com.barry.bourse.reactiveprojectbourse.exceptions.TransactionNotFoundException;
import com.barry.bourse.reactiveprojectbourse.models.Transaction;
import com.barry.bourse.reactiveprojectbourse.repositories.CompanyRepository;
import com.barry.bourse.reactiveprojectbourse.repositories.TransactionRepository;
import com.barry.bourse.reactiveprojectbourse.services.TransactionService;


import lombok.extern.log4j.Log4j2;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;
import reactor.util.function.Tuple2;

import java.math.BigDecimal;
import java.time.Duration;
import java.time.Instant;
import java.util.stream.Stream;


@Service
@Log4j2
public class TransactionServiceImpl implements TransactionService {


    private static final Logger LOGGER = LogManager.getLogger(TransactionServiceImpl.class);


    private final TransactionRepository transactionRepository;
    private final CompanyRepository companyRepository;

    public TransactionServiceImpl(TransactionRepository transactionRepository, CompanyRepository companyRepository) {
        this.transactionRepository = transactionRepository;
        this.companyRepository = companyRepository;
    }

    @Override
    public Flux<Transaction> findAllTransactions() {
        return transactionRepository.findAll()
                .onErrorResume(e-> {
                    LOGGER.error("Failed to retrieve all transactions from MongoDB", e);
                    return Flux.empty();
                });
    }

    @Override
    public Mono<Transaction> findTransactionById(String id) {
        return transactionRepository.findById(id)
                .switchIfEmpty(Mono.error(new TransactionNotFoundException(id)));
    }

    @Override
    public Mono<Void> deleteTransactionById(String id) {
        return transactionRepository.findById(id)
                .switchIfEmpty(Mono.error(new TransactionNotFoundException(id)))
                .flatMap(transaction -> transactionRepository.delete(transaction)
                            .doOnSuccess(v-> LOGGER.info("Transaction deleted successfully with id: {}", id))
                );
    }

    @Override
    public Mono<Transaction> saveTransaction(Transaction transaction) {
        return transactionRepository.save(transaction)
                .doOnSuccess(saved-> LOGGER.info("Transaction saved successfully: {}", saved));
    }

    @Override
    public Mono<Transaction> updateTransaction(String id, Transaction transaction) {
        transaction.setId(id);
        return transactionRepository.save(transaction);
    }

    @Override
    public Flux<Transaction> transactionsByCompany(String id) {
        return transactionRepository.findByCompany_Id(id);
    }

    @Override
    public Flux<Transaction> streamsTransactionsByCompany(String id) {
        return companyRepository.findById(id)
                .flatMapMany(company -> {
                    Flux<Long> interval = Flux.interval(Duration.ofMillis(1000));
                    Flux<Transaction> transactionFlux = Flux.fromStream(Stream.generate(() -> {
                        Transaction transaction=new Transaction();
                        transaction.setInstant(Instant.now());
                        transaction.setCompany(company);
                        transaction.setAmount(BigDecimal.valueOf(company.getPrice()*(1+(Math.random()*12-6)/100)));
                        return transaction;
                    }));
                    return Flux.zip(interval, transactionFlux)
                            .map(Tuple2::getT2);
                }).share();
    }

}
