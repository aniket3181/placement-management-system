package com.placement.pms.dto.application;

import com.placement.pms.entity.ApplicationStatus;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class ApplicationStatusUpdateDTO {

    @NotNull(message = "Status is required")
    private ApplicationStatus status;
}
