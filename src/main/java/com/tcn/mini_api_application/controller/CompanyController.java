package com.tcn.mini_api_application.controller;

import com.tcn.mini_api_application.dto.CompanyDTO;
import com.tcn.mini_api_application.entity.Company;
import com.tcn.mini_api_application.service.CompanyService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/companies")
@RequiredArgsConstructor
public class CompanyController {
    private final CompanyService companyService;

    @GetMapping
    public List<Company> getAllCompany() {
        return companyService.getAllCompany();
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public Company addCompany(@Valid @RequestBody CompanyDTO addCompany) {
        return companyService.addCompany(addCompany);
    }

    @PutMapping("/{id}")
    public Company editCompany(@PathVariable Long id, @Valid @RequestBody CompanyDTO editCompany) {
        return companyService.editCompany(editCompany, id);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteCompany(@PathVariable Long id) {
        companyService.deleteCompany(id);
    }
}
