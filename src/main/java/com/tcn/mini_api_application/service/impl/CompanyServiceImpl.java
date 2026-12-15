package com.tcn.mini_api_application.service.impl;

import com.tcn.mini_api_application.dto.CompanyDTO;
import com.tcn.mini_api_application.entity.Company;
import com.tcn.mini_api_application.exception.ResourceNotFoundException;
import com.tcn.mini_api_application.repository.CompanyRepository;
import com.tcn.mini_api_application.service.CompanyService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class CompanyServiceImpl implements CompanyService {
    private final CompanyRepository companyRepository;

    @Override
    public List<Company> getAllCompany() {
        return companyRepository.findAll();
    }

    @Override
    public Company addCompany (CompanyDTO addCompany) {
        Company company = Company.builder()
                .companyName(addCompany.getCompanyName())
                .address(addCompany.getAddress())
                .website(addCompany.getWebsite())
                .build();

        return companyRepository.save(company);
    }

    @Override
    public Company editCompany (CompanyDTO editCompany, Long id) {
        Company company = companyRepository.findById(id).orElseThrow(
                ()-> new ResourceNotFoundException("Không tìm thấy công ty")
        );

        company.setCompanyName(editCompany.getCompanyName());
        company.setAddress(editCompany.getAddress());
        company.setWebsite(editCompany.getWebsite());

        return companyRepository.save(company);
    }

    @Override
    public void deleteCompany (Long id) {
        Company company = companyRepository.findById(id).orElseThrow(
                ()-> new ResourceNotFoundException("Không tìm thấy công ty")
        );

        companyRepository.delete(company);
    }
}
