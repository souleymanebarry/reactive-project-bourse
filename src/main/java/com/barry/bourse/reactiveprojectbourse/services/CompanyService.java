package com.barry.bourse.reactiveprojectbourse.services;

import com.barry.bourse.reactiveprojectbourse.exceptions.CompanyNotFoundException;
import com.barry.bourse.reactiveprojectbourse.models.Company;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

public interface CompanyService {

    /**
     * Retrieves all companies from the database.
     * <p>
     * If an error occurs while fetching data from MongoDB, it will log the error
     * and return an empty {@link Flux}.
     *
     * @return a {@link Flux} emitting all {@link Company} instances found
     */
    Flux<Company> findAllCompanies();


    /**
     * Finds a company by its unique ID.
     *
     * @param id the unique identifier of the company
     * @return a {@link Mono} emitting the found {@link Company}, or an error if not found
     * @throws CompanyNotFoundException if no company exists with the given ID
     */
    Mono<Company> findCompanyById(String id);


    /**
     * Deletes a company by its unique ID.
     *
     * @param id the unique identifier of the company to delete
     * @return a {@link Mono} signaling completion of the deletion
     * @throws CompanyNotFoundException if no company exists with the given ID
     */
    Mono<Void> deleteCompanyById(String id);


    /**
     * Saves a new company into the database.
     *
     * @param company the {@link Company} instance to save
     * @return a {@link Mono} emitting the saved {@link Company}
     */
    Mono<Company> saveCompany(Company company);


    /**
     * Updates an existing company by replacing all its fields.
     *
     * @param id      the ID of the company to update
     * @param company the {@link Company} instance containing updated data
     * @return a {@link Mono} emitting the updated {@link Company}
     * @throws CompanyNotFoundException if no company exists with the given ID
     */
    Mono<Company> updateCompany(String id, Company company);

    /**
     * Partially updates a company's details.
     * <p>
     * Only non-null fields in {@code patchCompany} will be applied to the existing company.
     *
     * @param id           the ID of the company to patch
     * @param patchCompany the {@link Company} instance containing fields to update
     * @return a {@link Mono} emitting the updated {@link Company}
     * @throws CompanyNotFoundException if no company exists with the given ID
     */
    Mono<Company> patchCompanyDetails(String id, Company patchCompany);
}
