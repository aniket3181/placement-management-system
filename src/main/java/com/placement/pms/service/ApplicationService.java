package com.placement.pms.service;

import com.placement.pms.dto.application.ApplicationRequestDTO;
import com.placement.pms.dto.application.ApplicationResponseDTO;
import com.placement.pms.entity.ApplicationStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

public interface ApplicationService {
    ApplicationResponseDTO applyForJob(ApplicationRequestDTO dto);
    ApplicationResponseDTO updateStatus(Long id, ApplicationStatus status);
    ApplicationResponseDTO getApplicationById(Long id);
    Page<ApplicationResponseDTO> getAllApplications(Pageable pageable, Long studentId, Long jobId, ApplicationStatus status);
}
