package com.tcn.mini_api_application.service;

import com.tcn.mini_api_application.dto.JobDTO;
import com.tcn.mini_api_application.entity.Job;
import com.tcn.mini_api_application.entity.JobStatus;
import org.springframework.data.domain.Page;

import java.util.List;

public interface JobService {
    List<Job> getAllJob();

    Page<Job> searchJob (String keyword, String address, JobStatus status, int page, int size, String sortBy, String direction);

    Job addJob (JobDTO addJob, Long companyId);

    Job editJob (JobDTO editJob, Long id, Long companyId);

    void deleteJob (Long id);
}
