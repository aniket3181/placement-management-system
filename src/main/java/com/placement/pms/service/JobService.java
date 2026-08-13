package com.placement.pms.service;

import com.placement.pms.dto.job.JobRequestDTO;
import com.placement.pms.dto.job.JobResponseDTO;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

public interface JobService {
    JobResponseDTO createJob(JobRequestDTO dto);
    JobResponseDTO updateJob(Long id, JobRequestDTO dto);
    JobResponseDTO getJobById(Long id);
    Page<JobResponseDTO> getAllJobs(Pageable pageable, Boolean activeOnly, Long companyId);
    void deactivateJob(Long id);
    void activateJob(Long id);
    void deleteJob(Long id);
}
