package com.placement.pms.service.impl;

import com.placement.pms.dto.DashboardResponseDTO;
import com.placement.pms.entity.ApplicationStatus;
import com.placement.pms.repository.ApplicationRepository;
import com.placement.pms.repository.CompanyRepository;
import com.placement.pms.repository.JobRepository;
import com.placement.pms.repository.PlacementRepository;
import com.placement.pms.repository.StudentRepository;
import com.placement.pms.service.DashboardService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class DashboardServiceImpl implements DashboardService {

    private final StudentRepository studentRepository;
    private final CompanyRepository companyRepository;
    private final JobRepository jobRepository;
    private final ApplicationRepository applicationRepository;
    private final PlacementRepository placementRepository;

    @Override
    public DashboardResponseDTO getDashboardStats() {
        return DashboardResponseDTO.builder()
                .totalStudents(studentRepository.count())
                .totalCompanies(companyRepository.count())
                .activeJobs(jobRepository.countByActiveTrue())
                .totalApplications(applicationRepository.count())
                .shortlistedStudents(applicationRepository.countByStatus(ApplicationStatus.SHORTLISTED))
                .selectedStudents(applicationRepository.countByStatus(ApplicationStatus.SELECTED))
                .totalPlacements(placementRepository.count())
                .build();
    }
}
