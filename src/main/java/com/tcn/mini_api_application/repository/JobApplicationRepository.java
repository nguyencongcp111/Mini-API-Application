package com.tcn.mini_api_application.repository;

import com.tcn.mini_api_application.entity.JobApplication;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface JobApplicationRepository extends JpaRepository<JobApplication, Long> {
    boolean existsByJobIdAndApplicationEmail(Long jobId, String email);
}
