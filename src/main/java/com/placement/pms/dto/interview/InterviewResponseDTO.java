package com.placement.pms.dto.interview;

import com.placement.pms.entity.InterviewResult;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class InterviewResponseDTO {
    private Long id;
    private Long applicationId;
    private String studentName;
    private String jobTitle;
    private Integer roundNumber;
    private LocalDateTime scheduledDate;
    private InterviewResult result;
    private String feedback;
}
