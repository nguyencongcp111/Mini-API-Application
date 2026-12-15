package com.tcn.mini_api_application.service;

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
import com.tcn.mini_api_application.service.impl.ApplicationServiceImpl;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class ApplicationServiceImplTest {

    @Mock
    private JobRepository jobRepository;
    @Mock
    private ApplicationRepository applicationRepository;
    @Mock
    private JobApplicationRepository jobApplicationRepository;

    @InjectMocks
    private ApplicationServiceImpl applicationService;

    private Job job(JobStatus status) {
        return Job.builder().id(1L).title("Java Developer").jobStatus(status).build();
    }

    private ApplicationDTO dto(String email) {
        ApplicationDTO dto = new ApplicationDTO();
        dto.setFullName("Nguyễn Văn A");
        dto.setEmail(email);
        dto.setCvLink("https://example.com/cv.pdf");
        return dto;
    }

    @Test
    void applyJob_openJob_savesApplicationAndLinksToJob() {
        Job job = job(JobStatus.OPEN);
        when(jobRepository.findById(1L)).thenReturn(Optional.of(job));
        when(jobApplicationRepository.existsByJobIdAndApplicationEmail(1L, "a@mail.com")).thenReturn(false);
        when(applicationRepository.save(any(Application.class))).thenAnswer(inv -> inv.getArgument(0));
        when(jobApplicationRepository.save(any(JobApplication.class))).thenAnswer(inv -> inv.getArgument(0));

        JobApplication result = applicationService.applyJob(1L, dto("a@mail.com"));

        assertSame(job, result.getJob());
        assertEquals("a@mail.com", result.getApplication().getEmail());
        assertEquals("Nguyễn Văn A", result.getApplication().getFullName());
        verify(applicationRepository).save(any(Application.class));
        verify(jobApplicationRepository).save(any(JobApplication.class));
    }

    @Test
    void applyJob_jobNotFound_throwsNotFound() {
        when(jobRepository.findById(99L)).thenReturn(Optional.empty());

        assertThrows(ResourceNotFoundException.class, () -> applicationService.applyJob(99L, dto("a@mail.com")));

        verify(applicationRepository, never()).save(any());
        verify(jobApplicationRepository, never()).save(any());
    }

    @Test
    void applyJob_closedJob_throwsConflictAndSavesNothing() {
        when(jobRepository.findById(1L)).thenReturn(Optional.of(job(JobStatus.CLOSED)));

        assertThrows(ConflictException.class, () -> applicationService.applyJob(1L, dto("a@mail.com")));

        verify(applicationRepository, never()).save(any());
        verify(jobApplicationRepository, never()).save(any());
    }

    @Test
    void applyJob_duplicateEmailInSameJob_throwsConflictAndSavesNothing() {
        when(jobRepository.findById(1L)).thenReturn(Optional.of(job(JobStatus.OPEN)));
        when(jobApplicationRepository.existsByJobIdAndApplicationEmail(1L, "a@mail.com")).thenReturn(true);

        assertThrows(ConflictException.class, () -> applicationService.applyJob(1L, dto("a@mail.com")));

        verify(applicationRepository, never()).save(any());
        verify(jobApplicationRepository, never()).save(any());
    }

    @Test
    void applyJob_emailIsTrimmedAndLowercasedBeforeDuplicateCheck() {
        when(jobRepository.findById(1L)).thenReturn(Optional.of(job(JobStatus.OPEN)));
        when(jobApplicationRepository.existsByJobIdAndApplicationEmail(1L, "a@mail.com")).thenReturn(true);

        assertThrows(ConflictException.class, () -> applicationService.applyJob(1L, dto("  A@Mail.COM ")));

        verify(jobApplicationRepository).existsByJobIdAndApplicationEmail(1L, "a@mail.com");
    }
}
