package com.barry.bourse.reactiveprojectbourse.services.impl;

import com.barry.bourse.reactiveprojectbourse.exceptions.CompanyNotFoundException;
import com.barry.bourse.reactiveprojectbourse.models.Company;
import com.barry.bourse.reactiveprojectbourse.repositories.CompanyRepository;
import com.barry.bourse.reactiveprojectbourse.services.CompanyService;
import lombok.extern.log4j.Log4j2;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

@Service
@Log4j2
public class CompanyServiceImpl implements CompanyService {

    private static final Logger LOGGER = LogManager.getLogger(CompanyServiceImpl.class);

    private final CompanyRepository companyRepository;

    public CompanyServiceImpl(CompanyRepository companyRepository) {
        this.companyRepository = companyRepository;
    }

    @Override
    public Flux<Company> findAllCompanies() {
        return companyRepository.findAll()
                .onErrorResume(e-> {
                    LOGGER.error("Failed to retrieve all companies from MongoDB", e);
                    return Flux.empty();
                } );
    }

    @Override
    public Mono<Company> findCompanyById(String id) {
        return companyRepository.findById(id)
                .switchIfEmpty(Mono.error(new CompanyNotFoundException((id))));
    }


    @Override
    public Mono<Void> deleteCompanyById(String id) {
        return companyRepository.findById(id)                       // Mono<Company>
                .switchIfEmpty(Mono.error(new CompanyNotFoundException(id)))
                .flatMap(company -> companyRepository.delete(company) // Mono<Void>
                        .doOnSuccess(v -> LOGGER.info("Company deleted successfully with id: {}", id))
                );
    }

    @Override
    public Mono<Company> saveCompany(Company company) {
        return companyRepository.save(company)
                .doOnSuccess(saved -> LOGGER.info("Company saved successfully: {}", saved));
    }

    @Override
    public Mono<Company> updateCompany(String id, Company company) {
        return  companyRepository.findById(id)
                .switchIfEmpty(Mono.error(new CompanyNotFoundException(id)))
                .flatMap(existing -> {
                    company.setId(id);
                    return companyRepository.save(company);
                });
    }

    public Mono<Company> patchCompanyDetails(String id, Company patchCompany) {
        return companyRepository.findById(id)
                .switchIfEmpty(Mono.error(new CompanyNotFoundException(id)))
                .flatMap(existingCompany -> {
                    if (patchCompany.getName() != null) {
                        existingCompany.setName(patchCompany.getName());
                    }
                    if (patchCompany.getPrice() != null) {
                        existingCompany.setPrice(patchCompany.getPrice());
                    }
                    return companyRepository.save(existingCompany);
                })
                .doOnSuccess(updatedCompany -> LOGGER.info("Company patched successfully: {}", updatedCompany));
    }
}
