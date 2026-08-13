package com.placement.pms.service.impl;

import com.placement.pms.entity.Job;
import com.placement.pms.repository.CompanyRepository;
import com.placement.pms.repository.JobRepository;
import com.placement.pms.repository.SkillRepository;
import org.junit.jupiter.api.Test;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class JobServiceImplTest {
    @Test
    void returnsLegacyJobWithoutAssignedCompany() {
        JobRepository jobs = mock(JobRepository.class);
        Job legacyJob = Job.builder().id(1L).title("Legacy opening").build();
        when(jobs.findById(1L)).thenReturn(Optional.of(legacyJob));

        var response = new JobServiceImpl(jobs, mock(CompanyRepository.class), mock(SkillRepository.class))
                .getJobById(1L);

        assertNull(response.getCompanyId());
        assertEquals("Company not assigned", response.getCompanyName());
    }
}
