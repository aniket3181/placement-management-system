package com.placement.pms.service.impl;

import com.placement.pms.dto.DashboardResponseDTO;
import com.placement.pms.entity.ApplicationStatus;
import com.placement.pms.repository.ApplicationRepository;
import com.placement.pms.repository.CompanyRepository;
import com.placement.pms.repository.JobRepository;
import com.placement.pms.repository.PlacementRepository;
import com.placement.pms.repository.StudentRepository;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class DashboardServiceImplTest {

    @Test
    void aggregatesRepositoryCounts() {
        StudentRepository students = mock(StudentRepository.class);
        CompanyRepository companies = mock(CompanyRepository.class);
        JobRepository jobs = mock(JobRepository.class);
        ApplicationRepository applications = mock(ApplicationRepository.class);
        PlacementRepository placements = mock(PlacementRepository.class);
        when(students.count()).thenReturn(20L);
        when(companies.count()).thenReturn(4L);
        when(jobs.countByActiveTrue()).thenReturn(6L);
        when(applications.count()).thenReturn(15L);
        when(applications.countByStatus(ApplicationStatus.SHORTLISTED)).thenReturn(5L);
        when(applications.countByStatus(ApplicationStatus.SELECTED)).thenReturn(2L);
        when(placements.count()).thenReturn(2L);

        DashboardResponseDTO result = new DashboardServiceImpl(
                students, companies, jobs, applications, placements).getDashboardStats();

        assertEquals(20L, result.getTotalStudents());
        assertEquals(6L, result.getActiveJobs());
        assertEquals(2L, result.getTotalPlacements());
    }
}
