package com.tcn.mini_api_application.service.impl;

import com.tcn.mini_api_application.dto.JobDTO;
import com.tcn.mini_api_application.entity.Company;
import com.tcn.mini_api_application.entity.Job;
import com.tcn.mini_api_application.entity.JobStatus;
import com.tcn.mini_api_application.exception.BadRequestException;
import com.tcn.mini_api_application.exception.ResourceNotFoundException;
import com.tcn.mini_api_application.repository.CompanyRepository;
import com.tcn.mini_api_application.repository.JobRepository;
import com.tcn.mini_api_application.service.JobService;
import jakarta.persistence.criteria.Predicate;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.Set;

@Service
@RequiredArgsConstructor
public class JobServiceImpl implements JobService {
    private final JobRepository jobRepository;
    private final CompanyRepository companyRepository;

    private static final Set<String> SORT_FIELDS = Set.of("id", "title", "minimumWage", "maximumWage", "address", "jobStatus");
    private static final int MAX_PAGE_SIZE = 100;

    public List<Job> getAllJob() {
        return jobRepository.findAll();
    }

    public Page<Job> searchJob (String keyword, String address, JobStatus status, int page, int size, String sortBy, String direction) {
        if (page < 0) {
            throw new BadRequestException("Trang phải lớn hơn hoặc bằng 0");
        }
        if (size < 1 || size > MAX_PAGE_SIZE) {
            throw new BadRequestException("Kích thước trang phải từ 1 đến " + MAX_PAGE_SIZE);
        }
        if (!SORT_FIELDS.contains(sortBy)) {
            throw new BadRequestException("Không hỗ trợ sắp xếp theo: " + sortBy);
        }
        if (!"asc".equalsIgnoreCase(direction) && !"desc".equalsIgnoreCase(direction)) {
            throw new BadRequestException("Chiều sắp xếp chỉ nhận asc hoặc desc");
        }

        Sort sort = Sort.by(Sort.Direction.fromString(direction), sortBy);

        Specification<Job> spec = (root, query, cb) -> {
            List<Predicate> predicates = new ArrayList<>();

            if (keyword != null && !keyword.isBlank()) {
                String pattern = "%" + keyword.trim().toLowerCase() + "%";
                predicates.add(cb.or(
                        cb.like(cb.lower(root.<String>get("title")), pattern),
                        cb.like(cb.lower(root.<String>get("description")), pattern)
                ));
            }
            if (address != null && !address.isBlank()) {
                predicates.add(cb.like(cb.lower(root.<String>get("address")), "%" + address.trim().toLowerCase() + "%"));
            }
            if (status != null) {
                predicates.add(cb.equal(root.get("jobStatus"), status));
            }

            return cb.and(predicates.toArray(new Predicate[0]));
        };

        return jobRepository.findAll(spec, PageRequest.of(page, size, sort));
    }

    public Job addJob (JobDTO addJob, Long companyId) {
        Company company = companyRepository.findById(companyId)
                .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy công ty"));

        Job job = Job.builder()
                .title(addJob.getTitle())
                .description(addJob.getDescription())
                .minimumWage(addJob.getMinimumWage())
                .maximumWage(addJob.getMaximumWage())
                .address(addJob.getAddress())
                .jobStatus(addJob.getJobStatus())
                .company(company)
                .build();

        if (addJob.getMinimumWage() > addJob.getMaximumWage()) {
            throw new BadRequestException("Lương tối thiểu không được cao hơn lương tối đa");
        }

        return jobRepository.save(job);
    }

    public Job editJob (JobDTO editJob, Long id, Long companyId) {
        Job job = jobRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy việc làm"));

        Company company = companyRepository.findById(companyId)
                .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy công ty"));

        job.setTitle(editJob.getTitle());
        job.setDescription(editJob.getDescription());
        job.setMinimumWage(editJob.getMinimumWage());
        job.setMaximumWage(editJob.getMaximumWage());
        job.setAddress(editJob.getAddress());
        job.setJobStatus(editJob.getJobStatus());
        job.setCompany(company);

        if (editJob.getMinimumWage() > editJob.getMaximumWage()) {
            throw new BadRequestException("Lương tối thiểu không được cao hơn lương tối đa");
        }

        return jobRepository.save(job);
    }

    public void deleteJob (Long id) {
        Job job = jobRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy việc làm"));

        jobRepository.delete(job);
    }
}
