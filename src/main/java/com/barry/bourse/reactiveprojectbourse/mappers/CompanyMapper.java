package com.barry.bourse.reactiveprojectbourse.mappers;


import com.barry.bourse.reactiveprojectbourse.dtos.CompanyDTO;
import com.barry.bourse.reactiveprojectbourse.models.Company;
import org.mapstruct.Mapper;

@Mapper(componentModel = "spring")
public interface CompanyMapper {

    Company companyDtoToCompany(CompanyDTO companyDto);

    CompanyDTO companyToCompanyDto(Company company);



}
