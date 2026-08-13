package com.placement.pms.service.impl;

import com.placement.pms.dto.job.JobRequestDTO;
import com.placement.pms.dto.job.JobResponseDTO;
import com.placement.pms.entity.Company;
import com.placement.pms.entity.Job;
import com.placement.pms.entity.Skill;
import com.placement.pms.exception.ResourceNotFoundException;
import com.placement.pms.repository.CompanyRepository;
import com.placement.pms.repository.JobRepository;
import com.placement.pms.repository.SkillRepository;
import com.placement.pms.service.JobService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.HashSet;
import java.util.Set;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Transactional
public class JobServiceImpl implements JobService {

    private final JobRepository jobRepository;
    private final CompanyRepository companyRepository;
    private final SkillRepository skillRepository;

    @Override
    public JobResponseDTO createJob(JobRequestDTO dto) {
        Company company = companyRepository.findById(dto.getCompanyId())
                .orElseThrow(() -> new ResourceNotFoundException("Company not found with id: " + dto.getCompanyId()));

        Job job = Job.builder()
                .title(dto.getTitle())
                .description(dto.getDescription())
                .company(company)
                .eligibleBranches(dto.getEligibleBranches())
                .minCgpa(dto.getMinCgpa())
                .packageOffered(dto.getPackageOffered())
                .applicationDeadline(dto.getApplicationDeadline())
                .active(true)
                .requiredSkills(resolveSkills(dto.getRequiredSkills()))
                .build();

        return toResponseDTO(jobRepository.save(job));
    }

    @Override
    public JobResponseDTO updateJob(Long id, JobRequestDTO dto) {
        Job job = jobRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Job not found with id: " + id));
        Company company = companyRepository.findById(dto.getCompanyId())
                .orElseThrow(() -> new ResourceNotFoundException("Company not found with id: " + dto.getCompanyId()));

        job.setTitle(dto.getTitle());
        job.setDescription(dto.getDescription());
        job.setCompany(company);
        job.setEligibleBranches(dto.getEligibleBranches());
        job.setMinCgpa(dto.getMinCgpa());
        job.setPackageOffered(dto.getPackageOffered());
        job.setApplicationDeadline(dto.getApplicationDeadline());
        job.setRequiredSkills(resolveSkills(dto.getRequiredSkills()));

        return toResponseDTO(jobRepository.save(job));
    }

    @Override
    @Transactional(readOnly = true)
    public JobResponseDTO getJobById(Long id) {
        return jobRepository.findById(id)
                .map(this::toResponseDTO)
                .orElseThrow(() -> new ResourceNotFoundException("Job not found with id: " + id));
    }

    @Override
    @Transactional(readOnly = true)
    public Page<JobResponseDTO> getAllJobs(Pageable pageable, Boolean activeOnly, Long companyId) {
        Page<Job> page;
        if (companyId != null) {
            page = jobRepository.findByCompanyId(companyId, pageable);
        } else if (Boolean.TRUE.equals(activeOnly)) {
            page = jobRepository.findByActiveTrue(pageable);
        } else {
            page = jobRepository.findAll(pageable);
        }
        return page.map(this::toResponseDTO);
    }

    @Override
    public void deactivateJob(Long id) {
        Job job = jobRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Job not found with id: " + id));
        job.setActive(false);
        jobRepository.save(job);
    }

    @Override
    public void activateJob(Long id) {
        Job job = jobRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Job not found with id: " + id));
        job.setActive(true);
        jobRepository.save(job);
    }

    @Override
    public void deleteJob(Long id) {
        if (!jobRepository.existsById(id)) {
            throw new ResourceNotFoundException("Job not found with id: " + id);
        }
        jobRepository.deleteById(id);
    }

    private Set<Skill> resolveSkills(Set<String> skillNames) {
        if (skillNames == null || skillNames.isEmpty()) {
            return new HashSet<>();
        }
        return skillNames.stream()
                .map(name -> skillRepository.findByNameIgnoreCase(name.trim())
                        .orElseGet(() -> skillRepository.save(Skill.builder().name(name.trim()).build())))
                .collect(Collectors.toSet());
    }

    private JobResponseDTO toResponseDTO(Job job) {
        Company company = job.getCompany();
        return JobResponseDTO.builder()
                .id(job.getId())
                .title(job.getTitle())
                .description(job.getDescription())
                .companyId(company != null ? company.getId() : null)
                .companyName(company != null ? company.getName() : "Company not assigned")
                .eligibleBranches(job.getEligibleBranches())
                .minCgpa(job.getMinCgpa())
                .packageOffered(job.getPackageOffered())
                .applicationDeadline(job.getApplicationDeadline())
                .active(job.getActive())
                .requiredSkills(job.getRequiredSkills().stream().map(Skill::getName).collect(Collectors.toSet()))
                .build();
    }
}
