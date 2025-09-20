package com.barry.bourse.reactiveprojectbourse.repositories;

import com.barry.bourse.reactiveprojectbourse.models.Company;
import org.springframework.data.mongodb.repository.ReactiveMongoRepository;

public interface CompanyRepository extends ReactiveMongoRepository<Company, String> {
}
