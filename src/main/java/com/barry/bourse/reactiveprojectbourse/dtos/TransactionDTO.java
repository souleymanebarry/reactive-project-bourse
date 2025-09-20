package com.barry.bourse.reactiveprojectbourse.dtos;

import lombok.Data;

import java.math.BigDecimal;
import java.time.Instant;

@Data
public class TransactionDTO {

    private String id;
    private Instant instant;
    private BigDecimal amount;
    private CompanyDTO company;
}
