package com.barry.bourse.reactiveprojectbourse.mappers;


import com.barry.bourse.reactiveprojectbourse.dtos.TransactionDTO;
import com.barry.bourse.reactiveprojectbourse.models.Transaction;
import org.mapstruct.Mapper;


@Mapper(componentModel = "spring", uses = {CompanyMapper.class})
public interface TransactionMapper {

    Transaction transactionDtoToTransaction(TransactionDTO transactionDto);

    TransactionDTO transactionToTransactionDto(Transaction transaction);
}
