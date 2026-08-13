package com.placement.pms.dto.job;

import jakarta.validation.constraints.*;
import lombok.Data;

import java.time.LocalDate;
import java.util.Set;

@Data
public class JobRequestDTO {

    @NotBlank(message = "Job title is required")
    private String title;

    private String description;

    @NotNull(message = "Company id is required")
    private Long companyId;

    private String eligibleBranches;

    @DecimalMin(value = "0.0", message = "Minimum CGPA must be at least 0.0")
    @DecimalMax(value = "10.0", message = "Minimum CGPA cannot exceed 10.0")
    private Double minCgpa;

    @NotNull(message = "Package is required")
    @Positive(message = "Package must be positive")
    private Double packageOffered;

    @NotNull(message = "Application deadline is required")
    @FutureOrPresent(message = "Deadline cannot be in the past")
    private LocalDate applicationDeadline;

    private Set<String> requiredSkills;
}
