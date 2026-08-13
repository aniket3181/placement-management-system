package com.placement.pms.dto.interview;

import com.placement.pms.entity.InterviewResult;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class InterviewResultUpdateDTO {

    @NotNull(message = "Result is required")
    private InterviewResult result;

    private String feedback;
}
