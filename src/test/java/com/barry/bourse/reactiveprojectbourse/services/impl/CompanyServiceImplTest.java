package com.barry.bourse.reactiveprojectbourse.services.impl;


import com.barry.bourse.reactiveprojectbourse.exceptions.CompanyNotFoundException;
import com.barry.bourse.reactiveprojectbourse.models.Company;
import com.barry.bourse.reactiveprojectbourse.repositories.CompanyRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;
import reactor.test.StepVerifier;

import static org.assertj.core.api.AssertionsForClassTypes.assertThat;
import static org.assertj.core.api.AssertionsForClassTypes.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoMoreInteractions;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class CompanyServiceImplTest {

    @Mock
    private CompanyRepository companyRepository;

    @InjectMocks
    private CompanyServiceImpl companyService;


    @Test
    void shouldReturnAllCompaniesWhenRepositorySucceeds(){
        //given
        Company c1 = new Company("1", "AXA", 1200.0);
        Company c2 = new Company("2", "BNP",  900.0);

        when(companyRepository.findAll()).thenReturn(Flux.just(c1, c2));

        // when
        Flux<Company> result = companyService.findAllCompanies();

        // then
        StepVerifier.create(result)
                .expectNext(c1)
                .expectNext(c2)
                .verifyComplete();

        // verify
        verify(companyRepository, times(1)).findAll();
    }

    @Test
    void shouldReturnEmptyFluxWhenNoCompaniesExist() {
        // given
        when(companyRepository.findAll()).thenReturn(Flux.empty());

        // when
        Flux<Company> result = companyService.findAllCompanies();

        // then
        StepVerifier.create(result)
                .verifyComplete();   // no items

        verify(companyRepository).findAll();
    }

    @Test
    void shouldReturnEmptyFluxWhenRepositoryThrowsError() {
        // given
        when(companyRepository.findAll())
                .thenReturn(Flux.error(new RuntimeException("DB failure")));

        // when / then
        StepVerifier.create(companyService.findAllCompanies())
                .verifyComplete();    // The error is handled by onErrorResume

        verify(companyRepository).findAll();
    }


    @Test
    void shouldFindCompanyWhenCompanyIdExists() {
        //given
        Company company = new Company( "AXA", "AXA SERVICES", 1300.8678541);

        when(companyRepository.findById(anyString())).thenReturn(Mono.just(company));
        //when
        Mono<Company> result = companyService.findCompanyById(company.getId());

        // then
        StepVerifier.create(result)
                .assertNext(found -> {
                    assertThat(found)
                            .usingRecursiveComparison()
                            .isEqualTo(company); // compare all fields
                })
                .verifyComplete();


        // verify
        verify(companyRepository, times(1)).findById(anyString());
        verifyNoMoreInteractions(companyRepository);
    }

    @Test
    void shouldThrowExceptionWhenCompanyIdDoesNotExist() {
        //given
        Company company = new Company( "AXA", "AXA SERVICES", 1300.8678541);
        String companyId = company.getId();
        when(companyRepository.findById(companyId)).thenReturn(Mono.empty());

        // when & then

        assertThatThrownBy(() -> companyService.findCompanyById(companyId).block())
                .isInstanceOf(CompanyNotFoundException.class)
                .hasMessageContaining("Company not found with id: " + companyId);

        // verify
        verify(companyRepository, times(1)).findById(companyId);
    }

    @Test
    void shouldDeleteCompanyWhenCompanyIdExists() {
        //given
        Company company = new Company( "AXA", "AXA SERVICES", 1300.8678541);
        String companyId = company.getId();
        when(companyRepository.findById(companyId)).thenReturn(Mono.just(company));
        when(companyRepository.delete(company)).thenReturn(Mono.empty());

        // when
        Mono<Void> result = companyService.deleteCompanyById(companyId);

        // then
        StepVerifier.create(result)
                .verifyComplete();

        // verify
        verify(companyRepository, times(1)).findById(companyId);
        verify(companyRepository, times(1)).delete(company);
    }

    @Test
    void shouldThrowExceptionWhenCompanyIdNotFound() {
        //given
        Company company = new Company( "AXA", "AXA SERVICES", 1300.8678541);
        String companyId = company.getId();
        when(companyRepository.findById(companyId)).thenReturn(Mono.empty());

        // when & then
        assertThatThrownBy(() -> companyService.deleteCompanyById(companyId).block())
                .isInstanceOf(CompanyNotFoundException.class)
                .hasMessageContaining("Company not found with id: " + companyId);

        // verify
        verify(companyRepository, times(1)).findById(companyId);
        verify(companyRepository, never()).delete(company);
    }

    @Test
    void shouldSaveANewCompanyWhenAllFieldsAreValid() {
        //given
        Company company = new Company( "AXA", "AXA SERVICES", 1300.8678541);
        when(companyRepository.save(company)).thenReturn(Mono.just(company));

        // when
        Mono<Company> result = companyService.saveCompany(company);

        // then
        StepVerifier.create(result)
                .assertNext(t->{
                    assertThat(t.getId()).isEqualTo(company.getId());
                    assertThat(t.getName()).isEqualTo(company.getName());
                    assertThat(t.getPrice()).isEqualTo(company.getPrice());
                })
                .verifyComplete();

        // verify
        verify(companyRepository, times(1)).save(company);
    }

    @Test
    void shouldUpdateCompanyWhenIdAndCompanyAreValid() {
        // given
        String companyId = "AXA";
        Company existingCompany = new Company(companyId, "OLD_NAME", 1000.0);
        Company companyToUpdate = new Company(null, "AXA SERVICES", 1300.8678541);
        Company updatedCompany = new Company(companyId, "AXA SERVICES", 1300.8678541);

        when(companyRepository.findById(companyId)).thenReturn(Mono.just(existingCompany));
        when(companyRepository.save(any(Company.class))).thenReturn(Mono.just(updatedCompany));

        // when
        Mono<Company> result = companyService.updateCompany(companyId, companyToUpdate);

        // then
        StepVerifier.create(result)
                .assertNext(company -> {
                    assertThat(company.getId()).isEqualTo(companyId);
                    assertThat(company.getName()).isEqualTo(companyToUpdate.getName());
                    assertThat(company.getPrice()).isEqualTo(companyToUpdate.getPrice());
                })
                .verifyComplete();

        // verify
        verify(companyRepository, times(1)).findById(companyId);
        verify(companyRepository, times(1)).save(any(Company.class));
        verifyNoMoreInteractions(companyRepository);
    }

    @Test
    void shouldThrowExceptionWhenUpdatingNonExistingCompany() {
        String companyId = "UNKNOWN";
        Company companyToUpdate = new Company(null, "AXA SERVICES", 1300.0);

        when(companyRepository.findById(companyId)).thenReturn(Mono.empty());

        Mono<Company> result = companyService.updateCompany(companyId, companyToUpdate);

        StepVerifier.create(result)
                .expectErrorSatisfies(error -> assertThat(error)
                        .isInstanceOf(CompanyNotFoundException.class)
                        .hasMessageContaining("Company not found with id: " + companyId))
                .verify();

        verify(companyRepository, times(1)).findById(companyId);
        verify(companyRepository, never()).save(any());
    }


    @Test
    void shouldPatchCompanyWhenIdAndCompanyAreValid() {
        // given
        String companyId = "AXA";
        Company existingCompany = new Company(companyId, "AXA SERVICES", 1300.8678541);
        Company patchCompany = new Company(null, "AXA UPDATED", null);// only the name is patched
        Company updatedCompany = new Company(companyId, "AXA UPDATED", 1300.8678541);



        when(companyRepository.findById(anyString())).thenReturn(Mono.just(existingCompany));
        when(companyRepository.save(any(Company.class))).thenReturn(Mono.just(updatedCompany));

        // when
        Mono<Company> result = companyService.patchCompanyDetails(companyId, patchCompany);

        //then
        StepVerifier.create(result)
                .assertNext(company -> {
                    assertThat(company.getId()).isEqualTo(companyId);
                    assertThat(company.getName()).isEqualTo(patchCompany.getName());
                    assertThat(company.getPrice()).isEqualTo(existingCompany.getPrice());
                }).verifyComplete();

        // verify
        verify(companyRepository, times(1)).findById(anyString());
        verify(companyRepository, times(1)).save(any(Company.class));
    }

    @Test
    void shouldThrowExceptionWhenCompanyIdNotFoundOnPatch() {
        // given
        String companyId = "NON_EXISTED_ID";
        Company patchCompany = new Company(companyId, "Updated name", 20000.0092);
        when(companyRepository.findById(anyString())).thenReturn(Mono.empty());

        // when // then
        assertThatThrownBy( () -> companyService.patchCompanyDetails(companyId, patchCompany).block())
                .isInstanceOf(CompanyNotFoundException.class)
                .hasMessageContaining("Company not found with id: " + companyId);

        // verify
        verify(companyRepository, times(1)).findById(anyString());
        verify(companyRepository, never()).save(any(Company.class));
    }


    @Test
    void shouldNotModifyCompanyWhenPatchHasNoFields() {
        // given
        String companyId = "AXA";
        Company existing = new Company(companyId, "AXA SERVICES", 1300.86);
        Company patch = new Company(); // tout null
        Company updated = new Company(companyId, "AXA SERVICES", 1300.86);

        when(companyRepository.findById(companyId)).thenReturn(Mono.just(existing));
        when(companyRepository.save(any(Company.class))).thenReturn(Mono.just(updated));

        //when
        Mono<Company> result = companyService.patchCompanyDetails(companyId, patch);

        // then
        StepVerifier.create(result)
                .assertNext(c -> {
                    assertThat(c.getName()).isEqualTo(existing.getName());
                    assertThat(c.getPrice()).isEqualTo(existing.getPrice());
                })
                .verifyComplete();

        // verify
        verify(companyRepository,times(1)).findById(companyId);
        verify(companyRepository,times(1)).save(any(Company.class));
    }

    @Test
    void shouldPatchCompanyNameAndPriceWhenBothProvided() {
        // given
        String companyId = "AXA";
        Company existing = new Company(companyId, "AXA SERVICES", 1300.86);
        Company patch = new Company(null, "AXA NEW", 1999.99);
        Company updated = new Company(companyId, "AXA NEW", 1999.99);

        when(companyRepository.findById(companyId)).thenReturn(Mono.just(existing));
        when(companyRepository.save(any(Company.class))).thenReturn(Mono.just(updated));

        //when
        Mono<Company> result = companyService.patchCompanyDetails(companyId, patch);

        // then
        StepVerifier.create(result)
                .assertNext(company -> {
                    assertThat(company.getName()).isEqualTo(patch.getName());
                    assertThat(company.getPrice()).isEqualTo(patch.getPrice());
                })
                .verifyComplete();

        // verify
        verify(companyRepository ,times(1)).findById(companyId);
        verify(companyRepository ,times(1)).save(any(Company.class));
    }

    @Test
    void shouldPatchCompanyPriceWhenIdAndCompanyAreValid() {
        // given
        String companyId = "AXA";
        Company existing = new Company(companyId, "AXA SERVICES", 1300.86);
        Company patch = new Company(null, null, 2000.50);
        Company updated = new Company(companyId, "AXA SERVICES", 2000.50);

        when(companyRepository.findById(companyId)).thenReturn(Mono.just(existing));
        when(companyRepository.save(any(Company.class))).thenReturn(Mono.just(updated));

        // when
        Mono<Company> result = companyService.patchCompanyDetails(companyId, patch);

        // then
        StepVerifier.create(result)
                .assertNext(c -> {
                    assertThat(c.getId()).isEqualTo(companyId);
                    assertThat(c.getName()).isEqualTo(existing.getName()); // unchanged
                    assertThat(c.getPrice()).isEqualTo(patch.getPrice());
                })
                .verifyComplete();

        verify(companyRepository).findById(companyId);
        verify(companyRepository).save(any(Company.class));
    }

}
