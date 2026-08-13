package com.placement.pms.dto.placement;

import com.placement.pms.entity.PlacementStatus;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class PlacementResponseDTO {
    private Long id;
    private Long studentId;
    private String studentName;
    private Long companyId;
    private String companyName;
    private Long jobId;
    private String jobTitle;
    private Double packageOffered;
    private LocalDate joiningDate;
    private PlacementStatus status;
}
