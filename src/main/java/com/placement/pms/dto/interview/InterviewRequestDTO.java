package com.placement.pms.dto.interview;

import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.time.LocalDateTime;

@Data
public class InterviewRequestDTO {

    @NotNull(message = "Application id is required")
    private Long applicationId;

    @NotNull(message = "Round number is required")
    private Integer roundNumber;

    @NotNull(message = "Scheduled date is required")
    private LocalDateTime scheduledDate;
}
