package com.barry.bourse.reactiveprojectbourse.services;

import com.barry.bourse.reactiveprojectbourse.models.Company;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

public interface CompanyService {

    Flux<Company> findAllCompanies();

    Mono<Company> findCompanyById(String id);

    Mono<Void> deleteCompanyById(String id);

    Mono<Company> saveCompany(Company company);

    Mono<Company> updateCompany(String id, Company company);


    Mono<Company> patchCompanyDetails(String id, Company company);
}
