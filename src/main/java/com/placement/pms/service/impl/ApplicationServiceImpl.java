package com.placement.pms.service.impl;

import com.placement.pms.dto.application.ApplicationRequestDTO;
import com.placement.pms.dto.application.ApplicationResponseDTO;
import com.placement.pms.entity.Application;
import com.placement.pms.entity.ApplicationStatus;
import com.placement.pms.entity.Job;
import com.placement.pms.entity.Student;
import com.placement.pms.exception.ApplicationAlreadyExistsException;
import com.placement.pms.exception.ResourceNotFoundException;
import com.placement.pms.exception.StudentNotEligibleException;
import com.placement.pms.repository.ApplicationRepository;
import com.placement.pms.repository.JobRepository;
import com.placement.pms.repository.StudentRepository;
import com.placement.pms.service.ApplicationService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.Arrays;

@Service
@RequiredArgsConstructor
@Transactional
public class ApplicationServiceImpl implements ApplicationService {

    private final ApplicationRepository applicationRepository;
    private final StudentRepository studentRepository;
    private final JobRepository jobRepository;

    @Override
    public ApplicationResponseDTO applyForJob(ApplicationRequestDTO dto) {
        Student student = studentRepository.findById(dto.getStudentId())
                .orElseThrow(() -> new ResourceNotFoundException("Student not found with id: " + dto.getStudentId()));
        Job job = jobRepository.findById(dto.getJobId())
                .orElseThrow(() -> new ResourceNotFoundException("Job not found with id: " + dto.getJobId()));

        if (applicationRepository.findByStudentIdAndJobId(student.getId(), job.getId()).isPresent()) {
            throw new ApplicationAlreadyExistsException("Student has already applied for this job");
        }

        if (!Boolean.TRUE.equals(job.getActive())) {
            throw new StudentNotEligibleException("This job is no longer active");
        }
        if (job.getApplicationDeadline() != null && job.getApplicationDeadline().isBefore(LocalDate.now())) {
            throw new StudentNotEligibleException("Application deadline has passed for this job");
        }
        if (job.getMinCgpa() != null && (student.getCgpa() == null || student.getCgpa() < job.getMinCgpa())) {
            throw new StudentNotEligibleException("Student does not meet the minimum CGPA requirement for this job");
        }
        if (job.getEligibleBranches() != null && !job.getEligibleBranches().isBlank()) {
            boolean branchMatches = Arrays.stream(job.getEligibleBranches().split(","))
                    .map(String::trim)
                    .anyMatch(b -> b.equalsIgnoreCase(student.getBranch()));
            if (!branchMatches) {
                throw new StudentNotEligibleException("Student's branch is not eligible for this job");
            }
        }

        Application application = Application.builder()
                .student(student)
                .job(job)
                .status(ApplicationStatus.APPLIED)
                .build();

        return toResponseDTO(applicationRepository.save(application));
    }

    @Override
    public ApplicationResponseDTO updateStatus(Long id, ApplicationStatus status) {
        Application application = applicationRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Application not found with id: " + id));
        application.setStatus(status);
        return toResponseDTO(applicationRepository.save(application));
    }

    @Override
    @Transactional(readOnly = true)
    public ApplicationResponseDTO getApplicationById(Long id) {
        return applicationRepository.findById(id)
                .map(this::toResponseDTO)
                .orElseThrow(() -> new ResourceNotFoundException("Application not found with id: " + id));
    }

    @Override
    @Transactional(readOnly = true)
    public Page<ApplicationResponseDTO> getAllApplications(Pageable pageable, Long studentId, Long jobId, ApplicationStatus status) {
        Page<Application> page;
        if (studentId != null) {
            page = applicationRepository.findByStudentId(studentId, pageable);
        } else if (jobId != null) {
            page = applicationRepository.findByJobId(jobId, pageable);
        } else if (status != null) {
            page = applicationRepository.findByStatus(status, pageable);
        } else {
            page = applicationRepository.findAll(pageable);
        }
        return page.map(this::toResponseDTO);
    }

    private ApplicationResponseDTO toResponseDTO(Application application) {
        return ApplicationResponseDTO.builder()
                .id(application.getId())
                .studentId(application.getStudent().getId())
                .studentName(application.getStudent().getName())
                .jobId(application.getJob().getId())
                .jobTitle(application.getJob().getTitle())
                .companyName(application.getJob().getCompany().getName())
                .status(application.getStatus())
                .appliedDate(application.getAppliedDate())
                .build();
    }
}
