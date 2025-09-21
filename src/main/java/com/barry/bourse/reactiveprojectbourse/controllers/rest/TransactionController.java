package com.barry.bourse.reactiveprojectbourse.controllers.rest;

import com.barry.bourse.reactiveprojectbourse.dtos.TransactionDTO;
import com.barry.bourse.reactiveprojectbourse.mappers.TransactionMapper;
import com.barry.bourse.reactiveprojectbourse.models.Transaction;
import com.barry.bourse.reactiveprojectbourse.services.TransactionService;
import com.barry.bourse.reactiveprojectbourse.utils.Event;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.reactive.function.client.WebClient;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

@RestController
@RequestMapping("api/v1/transactions")
public class TransactionController {

    private final TransactionService transactionService;
    private final TransactionMapper transactionMapper;
    private final WebClient webClient;

    public TransactionController(TransactionService transactionService,
                                 TransactionMapper transactionMapper,
                                 WebClient webClient) {
        this.transactionService = transactionService;
        this.transactionMapper = transactionMapper;
        this.webClient = webClient;
    }


    @GetMapping
    public Flux<TransactionDTO> findAllTransactions() {
        return transactionService.findAllTransactions()
                .map(transactionMapper::transactionToTransactionDto);
    }

    @GetMapping("/{id}")
    public Mono<TransactionDTO> findTransactionById(@PathVariable String id) {
        return transactionService.findTransactionById(id)
                .map(transactionMapper::transactionToTransactionDto);
    }

    @PostMapping
    public Mono<TransactionDTO> saveTransaction(@RequestBody TransactionDTO transactionDto) {
        Transaction transaction = transactionMapper.transactionDtoToTransaction(transactionDto);
        return transactionService.saveTransaction(transaction)
                .map(transactionMapper::transactionToTransactionDto);
    }

    @DeleteMapping("/{id}")
    public Mono<Void> deleteTransactionById(@PathVariable String id) {
        return transactionService.deleteTransactionById(id);
    }


    @PutMapping("/{id}")
    public Mono<TransactionDTO> updateTransaction(@PathVariable String id, @RequestBody TransactionDTO transactionDto) {
        Transaction transaction = transactionMapper.transactionDtoToTransaction(transactionDto);
        return transactionService.updateTransaction(id, transaction)
                .map(transactionMapper::transactionToTransactionDto);
    }


    @GetMapping(value = "/streams", produces = MediaType.TEXT_EVENT_STREAM_VALUE)
    public Flux<TransactionDTO> streamTransactions() {
        return transactionService.findAllTransactions()
                .map(transactionMapper::transactionToTransactionDto);
    }

    @GetMapping(value = "/companyTransactions/{id}")
    public Flux<TransactionDTO> transactionsByCompany(@PathVariable String id) {
        return transactionService.transactionsByCompany(id)
                .map(transactionMapper::transactionToTransactionDto);
    }

    @GetMapping(value = "/streamsCompanyTransactions/{id}", produces = MediaType.TEXT_EVENT_STREAM_VALUE)
    public Flux<TransactionDTO> streamsTransactionsByCompany(@PathVariable String id) {
        return transactionService.streamsTransactionsByCompany(id)
                .map(transactionMapper::transactionToTransactionDto);
    }

    @GetMapping(value = "/events/{id}", produces = MediaType.TEXT_EVENT_STREAM_VALUE)
    public Flux<Double> streamEvents(@PathVariable String id) {
        return webClient.get()
                .uri(uriBuilder -> uriBuilder.path("/events/{id}").build(id))
                .accept(MediaType.TEXT_EVENT_STREAM)
                .retrieve()
                .bodyToFlux(Event.class)
                .map(Event::getValue);
    }

}
