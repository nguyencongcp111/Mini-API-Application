package com.tcn.mini_api_application.service.impl;

import com.tcn.mini_api_application.dto.ApplicationDTO;
import com.tcn.mini_api_application.entity.Application;
import com.tcn.mini_api_application.entity.Job;
import com.tcn.mini_api_application.entity.JobApplication;
import com.tcn.mini_api_application.entity.JobStatus;
import com.tcn.mini_api_application.exception.ConflictException;
import com.tcn.mini_api_application.exception.ResourceNotFoundException;
import com.tcn.mini_api_application.repository.ApplicationRepository;
import com.tcn.mini_api_application.repository.JobApplicationRepository;
import com.tcn.mini_api_application.repository.JobRepository;
import com.tcn.mini_api_application.service.ApplicationService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class ApplicationServiceImpl implements ApplicationService {
    private final JobRepository jobRepository;
    private final ApplicationRepository applicationRepository;
    private final JobApplicationRepository jobApplicationRepository;

    @Override
    @Transactional
    public JobApplication applyJob (Long jobId, ApplicationDTO addApplication) {
        Job job = jobRepository.findById(jobId)
                .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy việc làm"));

        if (job.getJobStatus() == JobStatus.CLOSED) {
            throw new ConflictException("Việc làm đã đóng, không nhận thêm hồ sơ");
        }

        String email = addApplication.getEmail().trim().toLowerCase();

        if (jobApplicationRepository.existsByJobIdAndApplicationEmail(jobId, email)) {
            throw new ConflictException("Email này đã ứng tuyển vào việc làm này");
        }

        Application application = Application.builder()
                .fullName(addApplication.getFullName().trim())
                .email(email)
                .cvLink(addApplication.getCvLink().trim())
                .build();

        application = applicationRepository.save(application);

        JobApplication jobApplication = JobApplication.builder()
                .job(job)
                .application(application)
                .build();

        return jobApplicationRepository.save(jobApplication);
    }
}
