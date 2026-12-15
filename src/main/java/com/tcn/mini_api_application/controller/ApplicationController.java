package com.tcn.mini_api_application.controller;

import com.tcn.mini_api_application.dto.ApplicationDTO;
import com.tcn.mini_api_application.entity.JobApplication;
import com.tcn.mini_api_application.service.ApplicationService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/jobs/{jobId}/applications")
@RequiredArgsConstructor
public class ApplicationController {
    private final ApplicationService applicationService;

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public JobApplication applyJob(@PathVariable Long jobId, @Valid @RequestBody ApplicationDTO addApplication) {
        return applicationService.applyJob(jobId, addApplication);
    }
}
