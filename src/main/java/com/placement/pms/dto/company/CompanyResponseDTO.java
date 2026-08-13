package com.placement.pms.dto.company;

import com.placement.pms.entity.CompanyStatus;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class CompanyResponseDTO {
    private Long id;
    private String name;
    private String description;
    private String contactPerson;
    private String contactEmail;
    private String contactPhone;
    private CompanyStatus status;
    private int totalJobs;
}
