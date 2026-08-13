package com.placement.pms.dto.job;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;
import java.util.Set;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class JobResponseDTO {
    private Long id;
    private String title;
    private String description;
    private Long companyId;
    private String companyName;
    private String eligibleBranches;
    private Double minCgpa;
    private Double packageOffered;
    private LocalDate applicationDeadline;
    private Boolean active;
    private Set<String> requiredSkills;
}
