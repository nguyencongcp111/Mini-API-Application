package com.tcn.mini_api_application.controller;

import com.tcn.mini_api_application.dto.JobDTO;
import com.tcn.mini_api_application.entity.Job;
import com.tcn.mini_api_application.entity.JobStatus;
import com.tcn.mini_api_application.service.JobService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.web.PagedModel;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/jobs")
@RequiredArgsConstructor
public class JobController {
    private final JobService jobService;

    @GetMapping
    public PagedModel<Job> searchJob(@RequestParam(required = false) String keyword,
                                     @RequestParam(required = false) String address,
                                     @RequestParam(required = false) JobStatus status,
                                     @RequestParam(defaultValue = "0") int page,
                                     @RequestParam(defaultValue = "10") int size,
                                     @RequestParam(defaultValue = "id") String sortBy,
                                     @RequestParam(defaultValue = "asc") String direction) {
        return new PagedModel<>(jobService.searchJob(keyword, address, status, page, size, sortBy, direction));
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public Job addJob(@Valid @RequestBody JobDTO addJob) {
        return jobService.addJob(addJob, addJob.getCompanyId());
    }

    @PutMapping("/{id}")
    public Job editJob(@PathVariable Long id, @Valid @RequestBody JobDTO editJob) {
        return jobService.editJob(editJob, id, editJob.getCompanyId());
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteJob(@PathVariable Long id) {
        jobService.deleteJob(id);
    }
}
