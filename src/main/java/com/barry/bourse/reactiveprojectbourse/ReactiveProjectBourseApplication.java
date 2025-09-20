package com.barry.bourse.reactiveprojectbourse;

import com.barry.bourse.reactiveprojectbourse.models.Company;
import com.barry.bourse.reactiveprojectbourse.models.Transaction;
import com.barry.bourse.reactiveprojectbourse.repositories.CompanyRepository;
import com.barry.bourse.reactiveprojectbourse.repositories.TransactionRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;

import java.math.BigDecimal;
import java.time.Instant;

import java.util.stream.Stream;

@SpringBootApplication
public class ReactiveProjectBourseApplication {

	public static void main(String[] args) {
		SpringApplication.run(ReactiveProjectBourseApplication.class, args);
	}

	//@Bean
	CommandLineRunner start(CompanyRepository companyRepository,
							TransactionRepository transactionRepository) {
		return args -> {
			companyRepository.deleteAll().subscribe(null, null, ()-> Stream.of("SOCIETE_GENERALE", "AXA", "NETFLIX", "AWS")
					.forEach(name -> {
						Company company = new Company(name, name, 100 + Math.random() * 900);
						companyRepository.save(company).subscribe(saved -> System.out.println("Saved: " + saved.toString()));
					}));

			System.out.println("............................");


			transactionRepository.deleteAll().subscribe(null,null,
					()-> Stream.of("SOCIETE_GENERALE", "AXA", "NETFLIX", "AWS").forEach(s->
					companyRepository.findById(s).subscribe(soc->{
				for (int i = 0; i <10 ; i++) {
					Transaction transaction=new Transaction();
					transaction.setInstant(Instant.now());
					transaction.setCompany(soc);
					transaction.setAmount(BigDecimal.valueOf(soc.getPrice()*(1+(Math.random()*12-6)/100)));
					transactionRepository.save(transaction).subscribe(t-> System.out.println(t.toString()));
				}
			})));


		};
	}

}
