package com.placement.pms.dto.placement;

import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.time.LocalDate;

@Data
public class PlacementRequestDTO {

    @NotNull(message = "Application id is required")
    private Long applicationId;

    @NotNull(message = "Joining date is required")
    private LocalDate joiningDate;

    private Double packageOffered;
}
