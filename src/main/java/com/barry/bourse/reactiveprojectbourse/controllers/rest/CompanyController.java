package com.barry.bourse.reactiveprojectbourse.controllers.rest;

import com.barry.bourse.reactiveprojectbourse.dtos.CompanyDTO;
import com.barry.bourse.reactiveprojectbourse.mappers.CompanyMapper;
import com.barry.bourse.reactiveprojectbourse.models.Company;
import com.barry.bourse.reactiveprojectbourse.services.CompanyService;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

@RestController
@RequestMapping("api/v1/companies")
public class CompanyController {

    private final CompanyService companyService;
    private final CompanyMapper companyMapper;

    public CompanyController(CompanyService companyService, CompanyMapper companyMapper) {
        this.companyService = companyService;
        this.companyMapper = companyMapper;
    }

    @GetMapping
    public Flux<CompanyDTO> findAllCompanies() {
        return companyService.findAllCompanies()
                .map(companyMapper::companyToCompanyDto);
    }

    @GetMapping("/{id}")
    public Mono<CompanyDTO> findCompanyById(@PathVariable String id) {
        return companyService.findCompanyById(id)
                .map(companyMapper::companyToCompanyDto);
    }

    @PostMapping
    public Mono<CompanyDTO> createCompany(@RequestBody CompanyDTO companyDto) {
        Company company = companyMapper.companyDtoToCompany(companyDto);
        return companyService.saveCompany(company)
                .map(companyMapper::companyToCompanyDto);
    }

    @DeleteMapping("/{id}")
    public Mono<Void> deleteCompanyById(@PathVariable String id) {
        return companyService.deleteCompanyById(id);
    }


    @PutMapping("/{id}")
    public Mono<CompanyDTO> updateCompany(@PathVariable String id, @RequestBody CompanyDTO companyDto) {
        Company company = companyMapper.companyDtoToCompany(companyDto);
        return companyService.updateCompany(id, company)
                .map(companyMapper ::companyToCompanyDto);
    }

    @PatchMapping("/{id}")
    public Mono<CompanyDTO> patchCompanyDetails(@PathVariable String id, @RequestBody  CompanyDTO companyDto) {
        Company company = companyMapper.companyDtoToCompany(companyDto);
        return companyService.patchCompanyDetails(id, company).map(companyMapper::companyToCompanyDto);
    }
}
