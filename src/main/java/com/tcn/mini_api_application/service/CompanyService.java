package com.tcn.mini_api_application.service;

import com.tcn.mini_api_application.dto.CompanyDTO;
import com.tcn.mini_api_application.entity.Company;

import java.util.List;

public interface CompanyService {
    List<Company> getAllCompany();

    Company addCompany (CompanyDTO addCompany);

    Company editCompany (CompanyDTO editCompany, Long id);

    void deleteCompany (Long id);
}
