package com.barry.bourse.reactiveprojectbourse.dtos;


import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class CompanyDTO {

    private String id;
    private String name;
    private Double price;
}
