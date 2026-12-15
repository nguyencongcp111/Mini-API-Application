package com.tcn.mini_api_application.service;

import com.tcn.mini_api_application.dto.ApplicationDTO;
import com.tcn.mini_api_application.entity.JobApplication;

public interface ApplicationService {
    JobApplication applyJob (Long jobId, ApplicationDTO addApplication);
}
