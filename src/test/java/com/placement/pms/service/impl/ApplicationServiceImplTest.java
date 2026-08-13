package com.placement.pms.service.impl;

import com.placement.pms.dto.application.ApplicationRequestDTO;
import com.placement.pms.entity.Application;
import com.placement.pms.entity.Company;
import com.placement.pms.entity.Job;
import com.placement.pms.entity.Student;
import com.placement.pms.exception.ApplicationAlreadyExistsException;
import com.placement.pms.exception.StudentNotEligibleException;
import com.placement.pms.repository.ApplicationRepository;
import com.placement.pms.repository.JobRepository;
import com.placement.pms.repository.StudentRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class ApplicationServiceImplTest {

    private ApplicationRepository applicationRepository;
    private StudentRepository studentRepository;
    private JobRepository jobRepository;
    private ApplicationServiceImpl service;
    private ApplicationRequestDTO request;
    private Student student;
    private Job job;

    @BeforeEach
    void setUp() {
        applicationRepository = mock(ApplicationRepository.class);
        studentRepository = mock(StudentRepository.class);
        jobRepository = mock(JobRepository.class);
        service = new ApplicationServiceImpl(applicationRepository, studentRepository, jobRepository);

        request = new ApplicationRequestDTO();
        request.setStudentId(1L);
        request.setJobId(2L);
        student = Student.builder().id(1L).name("Asha").branch("CSE").cgpa(8.2).build();
        Company company = Company.builder().id(3L).name("Acme").build();
        job = Job.builder().id(2L).title("Engineer").company(company).active(true)
                .minCgpa(7.0).eligibleBranches("CSE, IT")
                .applicationDeadline(LocalDate.now().plusDays(1)).build();
        when(studentRepository.findById(1L)).thenReturn(Optional.of(student));
        when(jobRepository.findById(2L)).thenReturn(Optional.of(job));
    }

    @Test
    void appliesWhenStudentIsEligible() {
        when(applicationRepository.findByStudentIdAndJobId(1L, 2L)).thenReturn(Optional.empty());
        when(applicationRepository.save(any(Application.class))).thenAnswer(invocation -> {
            Application saved = invocation.getArgument(0);
            saved.setId(10L);
            return saved;
        });

        assertEquals(10L, service.applyForJob(request).getId());
        verify(applicationRepository).save(any(Application.class));
    }

    @Test
    void rejectsDuplicateApplication() {
        when(applicationRepository.findByStudentIdAndJobId(1L, 2L))
                .thenReturn(Optional.of(Application.builder().build()));

        assertThrows(ApplicationAlreadyExistsException.class, () -> service.applyForJob(request));
        verify(applicationRepository, never()).save(any());
    }

    @Test
    void rejectsStudentBelowMinimumCgpa() {
        student.setCgpa(6.9);
        when(applicationRepository.findByStudentIdAndJobId(1L, 2L)).thenReturn(Optional.empty());

        assertThrows(StudentNotEligibleException.class, () -> service.applyForJob(request));
        verify(applicationRepository, never()).save(any());
    }
}
