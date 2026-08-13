package com.placement.pms.dto.student;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.Set;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class StudentResponseDTO {
    private Long id;
    private String name;
    private String email;
    private String phone;
    private String branch;
    private Double cgpa;
    private String resumeSummary;
    private Boolean active;
    private LocalDateTime createdAt;
    private Set<String> skills;
}
