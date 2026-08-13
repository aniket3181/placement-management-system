package com.placement.pms.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class DashboardResponseDTO {
    private long totalStudents;
    private long totalCompanies;
    private long activeJobs;
    private long totalApplications;
    private long shortlistedStudents;
    private long selectedStudents;
    private long totalPlacements;
}
