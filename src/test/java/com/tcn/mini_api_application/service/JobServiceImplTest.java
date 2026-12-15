package com.tcn.mini_api_application.service;

import com.tcn.mini_api_application.dto.JobDTO;
import com.tcn.mini_api_application.entity.Company;
import com.tcn.mini_api_application.entity.Job;
import com.tcn.mini_api_application.entity.JobStatus;
import com.tcn.mini_api_application.exception.BadRequestException;
import com.tcn.mini_api_application.exception.ResourceNotFoundException;
import com.tcn.mini_api_application.repository.CompanyRepository;
import com.tcn.mini_api_application.repository.JobRepository;
import com.tcn.mini_api_application.service.impl.JobServiceImpl;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class JobServiceImplTest {

    @Mock
    private JobRepository jobRepository;
    @Mock
    private CompanyRepository companyRepository;

    @InjectMocks
    private JobServiceImpl jobService;

    private JobDTO jobDto(double min, double max) {
        JobDTO dto = new JobDTO();
        dto.setTitle("Java Developer");
        dto.setDescription("Spring Boot");
        dto.setMinimumWage(min);
        dto.setMaximumWage(max);
        dto.setAddress("Hà Nội");
        dto.setJobStatus(JobStatus.OPEN);
        dto.setCompanyId(1L);
        return dto;
    }

    @Test
    @SuppressWarnings("unchecked")
    void searchJob_buildsPageRequestWithSort() {
        Page<Job> page = new PageImpl<>(List.of());
        when(jobRepository.findAll(any(Specification.class), any(Pageable.class))).thenReturn(page);

        Page<Job> result = jobService.searchJob("java", "Hà Nội", JobStatus.OPEN, 2, 5, "minimumWage", "desc");

        assertEquals(page, result);
        ArgumentCaptor<Pageable> captor = ArgumentCaptor.forClass(Pageable.class);
        verify(jobRepository).findAll(any(Specification.class), captor.capture());
        Pageable pageable = captor.getValue();
        assertEquals(2, pageable.getPageNumber());
        assertEquals(5, pageable.getPageSize());
        assertEquals(Sort.Direction.DESC, pageable.getSort().getOrderFor("minimumWage").getDirection());
    }

    @Test
    void searchJob_unknownSortField_throwsBadRequest() {
        assertThrows(BadRequestException.class,
                () -> jobService.searchJob(null, null, null, 0, 10, "password", "asc"));

        verify(jobRepository, never()).findAll(any(Specification.class), any(Pageable.class));
    }

    @Test
    void searchJob_invalidPageOrSize_throwsBadRequest() {
        assertThrows(BadRequestException.class,
                () -> jobService.searchJob(null, null, null, -1, 10, "id", "asc"));
        assertThrows(BadRequestException.class,
                () -> jobService.searchJob(null, null, null, 0, 0, "id", "asc"));
        assertThrows(BadRequestException.class,
                () -> jobService.searchJob(null, null, null, 0, 1000, "id", "asc"));
    }

    @Test
    void searchJob_invalidDirection_throwsBadRequest() {
        assertThrows(BadRequestException.class,
                () -> jobService.searchJob(null, null, null, 0, 10, "id", "up"));
    }

    @Test
    void addJob_minimumWageGreaterThanMaximum_throwsBadRequest() {
        when(companyRepository.findById(1L)).thenReturn(Optional.of(new Company()));

        assertThrows(BadRequestException.class, () -> jobService.addJob(jobDto(30, 10), 1L));

        verify(jobRepository, never()).save(any());
    }

    @Test
    void addJob_companyNotFound_throwsNotFound() {
        when(companyRepository.findById(9L)).thenReturn(Optional.empty());

        assertThrows(ResourceNotFoundException.class, () -> jobService.addJob(jobDto(10, 30), 9L));

        verify(jobRepository, never()).save(any());
    }
}
