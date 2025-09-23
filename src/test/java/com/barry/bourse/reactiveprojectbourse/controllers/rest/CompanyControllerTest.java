package com.barry.bourse.reactiveprojectbourse.controllers.rest;


import com.barry.bourse.reactiveprojectbourse.dtos.CompanyDTO;
import com.barry.bourse.reactiveprojectbourse.exceptions.CompanyNotFoundException;
import com.barry.bourse.reactiveprojectbourse.mappers.CompanyMapper;
import com.barry.bourse.reactiveprojectbourse.models.Company;
import com.barry.bourse.reactiveprojectbourse.services.CompanyService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.reactive.WebFluxTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.reactive.server.WebTestClient;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@WebFluxTest(CompanyController.class)
class CompanyControllerTest {

    @Autowired
    private WebTestClient webTestClient;

    @MockBean
    private CompanyService companyService;

    @MockBean
    private CompanyMapper companyMapper;


    @Test
    void shouldReturnAllCompanies() {
        // given
        Company company1 = new Company("AXA", "AXA", 1300.0);
        Company company2 = new Company("BNP", "BNP", 1200.0);
        Company company3 = new Company("SOCIETE", "SOCIETE", 1500.0);

        CompanyDTO dto1 = new CompanyDTO("AXA", "AXA", 1300.0);
        CompanyDTO dto2 = new CompanyDTO("BNP", "BNP", 1200.0);
        CompanyDTO dto3 = new CompanyDTO("SOCIETE", "SOCIETE", 1500.0);

        when(companyService.findAllCompanies()).thenReturn(Flux.just(company1, company2, company3));
        when(companyMapper.companyToCompanyDto(company1)).thenReturn(dto1);
        when(companyMapper.companyToCompanyDto(company2)).thenReturn(dto2);
        when(companyMapper.companyToCompanyDto(company3)).thenReturn(dto3);

        // when & then
        webTestClient.get()
                .uri("/api/v1/companies")
                .exchange()
                .expectStatus().isOk()
                .expectBodyList(CompanyDTO.class)
                .hasSize(3)
                .contains(dto1, dto2, dto3);

    }

    @Test
    void shouldReturnCompanyById() {
        // given
        String companyId = "1";
        Company company = new Company("1", "AXA", 1300.0);
        CompanyDTO companyDTO = new CompanyDTO("1", "AXA", 1300.0);

        when(companyService.findCompanyById(companyId)).thenReturn(Mono.just(company));
        when(companyMapper.companyToCompanyDto(company)).thenReturn(companyDTO);

        // when & then
        webTestClient.get()
                .uri("/api/v1/companies/{id}", companyId)
                .exchange()
                .expectStatus().isOk()
                .expectBody(CompanyDTO.class)
                .isEqualTo(companyDTO);
    }

    @Test
    void shouldReturnNotFoundWhenCompanyDoesNotExist() {
        // given
        String companyId = "999";
        when(companyService.findCompanyById(companyId))
                .thenReturn(Mono.error(new CompanyNotFoundException(companyId)));

        // when & then
        webTestClient.get()
                .uri("/api/v1/companies/{id}", companyId)
                .exchange()
                .expectStatus().isNotFound()
                .expectBody(String.class)
                .isEqualTo("Company not found with id: " + companyId);
    }

    @Test
    void shouldCreateCompanySuccessfully() {
        // given
        CompanyDTO requestDto = new CompanyDTO(null, "AXA", 1300.0);
        CompanyDTO responseDto = new CompanyDTO("1", "AXA", 1300.0);
        Company companyToSave = new Company(null, "AXA", 1300.0);
        Company savedCompany = new Company("1", "AXA", 1300.0);

        when(companyMapper.companyDtoToCompany(requestDto)).thenReturn(companyToSave);
        // service save
        when(companyService.saveCompany(companyToSave)).thenReturn(Mono.just(savedCompany));
        // mapping Entity -> DTO
        when(companyMapper.companyToCompanyDto(savedCompany)).thenReturn(responseDto);

        // when & then
        webTestClient.post()
                .uri("/api/v1/companies")
                .contentType(MediaType.APPLICATION_JSON)
                .bodyValue(requestDto)                     // JSON sent in the request
                .exchange()
                .expectStatus().isOk()
                // ✅ 2)  We verify the JSON type in the response
                .expectHeader().contentType(MediaType.APPLICATION_JSON)
                // the response body is verified
                .expectBody(CompanyDTO.class)
                .value(dto -> {
                    assertEquals(savedCompany.getId(), dto.getId());
                    assertEquals(savedCompany.getName(), dto.getName());
                    assertEquals(savedCompany.getPrice(), dto.getPrice());
                });

        // verification that the mocks have been called
        verify(companyMapper).companyDtoToCompany(requestDto);
        verify(companyService).saveCompany(companyToSave);
        verify(companyMapper).companyToCompanyDto(savedCompany);
    }

    @Test
    void shouldDeleteCompanySuccessfully() {
        // given
        String companyId = "123";

        when(companyService.deleteCompanyById(companyId)).thenReturn(Mono.empty());

        // when & then
        webTestClient.delete()
                .uri("/api/v1/companies/{id}", companyId)
                .exchange()
                .expectStatus().isOk()        // ✅ 200 OK by default (since Mono<Void>)
                .expectBody().isEmpty();      // ✅ no content expected

        // verify
        verify(companyService).deleteCompanyById(companyId);
    }

    @Test
    void shouldUpdateCompanySuccessfully() {
        // given
        String companyId = "123";

        CompanyDTO requestDto = new CompanyDTO();
        requestDto.setId(companyId);
        requestDto.setName("Updated Corp");

        Company companyEntity = new Company();
        companyEntity.setId(companyId);
        companyEntity.setName("Updated Corp");

        // object returned by the service after the update
        Company updatedCompany = new Company();
        updatedCompany.setId(companyId);
        updatedCompany.setName("Updated Corp");

        CompanyDTO updatedDto = new CompanyDTO();
        updatedDto.setId(companyId);
        updatedDto.setName("Updated Corp");

        when(companyMapper.companyDtoToCompany(requestDto)).thenReturn(companyEntity);
        when(companyMapper.companyToCompanyDto(updatedCompany)).thenReturn(updatedDto);

        when(companyService.updateCompany(companyId, companyEntity))
                .thenReturn(Mono.just(updatedCompany));

        // when & then
        webTestClient.put()
                .uri("/api/v1/companies/{id}", companyId)
                .contentType(MediaType.APPLICATION_JSON)
                .bodyValue(requestDto)
                .exchange()
                .expectStatus().isOk()
                .expectBody(CompanyDTO.class)
                .value(response -> {
                    assertEquals(companyId, response.getId());
                    assertEquals("Updated Corp", response.getName());
                });

        // verify
        verify(companyService).updateCompany(companyId, companyEntity);
        verify(companyMapper).companyDtoToCompany(requestDto);
        verify(companyMapper).companyToCompanyDto(updatedCompany);
    }

    @Test
    void shouldReturnNotFoundWhenCompanyDoesNotExistForUpdate() {
        String companyId = "999";

        CompanyDTO requestDto = new CompanyDTO();
        requestDto.setName("Any Name");

        Company companyEntity = new Company();
        companyEntity.setName("Any Name");

        when(companyMapper.companyDtoToCompany(requestDto)).thenReturn(companyEntity);
        when(companyService.updateCompany(companyId, companyEntity))
                .thenReturn(Mono.error(new CompanyNotFoundException(companyId)));

        webTestClient.put()
                .uri("/api/v1/companies/{id}", companyId)
                .contentType(MediaType.APPLICATION_JSON)
                .bodyValue(requestDto)
                .exchange()
                .expectStatus().isNotFound()
                .expectBody(String.class)
                .isEqualTo("Company not found with id: " + companyId);
    }


    @Test
    void shouldReturnNotFoundWhenPatchCompanyDoesNotExist() {
        // given
        String companyId = "999";
        CompanyDTO patchDto = new CompanyDTO();
        patchDto.setName("DoesNotExist");

        Company companyEntity = new Company();
        companyEntity.setName("DoesNotExist");

        when(companyMapper.companyDtoToCompany(patchDto)).thenReturn(companyEntity);
        when(companyService.patchCompanyDetails(companyId, companyEntity))
                .thenReturn(Mono.error(new CompanyNotFoundException(companyId)));

        // when & then
        webTestClient.patch()
                .uri("/api/v1/companies/{id}", companyId)
                .bodyValue(patchDto)
                .exchange()
                .expectStatus().isNotFound()
                .expectBody(String.class)
                .isEqualTo("Company not found with id: " + companyId);
    }
}
